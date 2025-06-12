package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.VirtualSpecificServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Is the specific server that manages messages coming from and to the Clients that use RMI.
 *
 * @author Daniele Panza, Alessandro Palliccia
 */
public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {
    private static final Logger logger = LogManager.getLogger(ServerRMI.class);
    private static final int PING_THREAD_WAIT_MILLS = 100;
    private final Server server;
    private final Object mapsLock = new Object();
    private final PingThread pingThread;
    private final ConcurrentHashMap<String, VirtualViewRMI> viewMap;
    private final ConcurrentHashMap<String, ExecutorService> executorsMap;

    /**
     * Initializes a new instance of the ServerRMI class.
     *
     * @param server the server instance associated with this RMI server
     * @throws RemoteException if there is an error during remote method invocation
     */
    public ServerRMI(Server server) throws RemoteException {
        this.server = server;
        viewMap = new ConcurrentHashMap<>();
        executorsMap = new ConcurrentHashMap<>();
        pingThread = new PingThread();
        pingThread.start();
    }

    /**
     * Connects a new client to the server using the RMI framework. This method maps the sender
     * of the input command to the corresponding client and initializes a dedicated thread executor
     * for the client.
     * It also processes the given input command using the server's logic, and verifies if another client
     * has already taken the nickname of the player: to do so double-checks the presence of that nickname either in the
     * {@code viewMap} and in {@code Server} data structures.
     *
     * @param inputCommand the command sent by the client
     * @param client       an object implementing the VirtualViewRMI interface that represents the RMI client client
     */
    @Override
    public void connect(InputCommand inputCommand, VirtualViewRMI client) {
        String sender = inputCommand.getSender();
        boolean nicknameExists = server.lookUpForName(sender);

        if (nicknameExists) {
            String prompt = "Nickname already taken";
            handleInvalidName(inputCommand, client, prompt);
            return;
        }

        synchronized (mapsLock) {

            // Double-check if the client was added by another thread in the meantime
            if (viewMap.containsKey(sender)) {
                nicknameExists = true;
            } else {
                //Assign an executor to this player
                ExecutorService clientExecutor = Executors.newSingleThreadExecutor();

                viewMap.put(sender, client);
                executorsMap.put(sender, clientExecutor);
                //Execute the connect command and populates data structures with the new player instance
                clientExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(inputCommand);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }

        if (nicknameExists) {
            /*
            This handles the case where the client was added by another
            thread between the initial check and acquiring the lock.
             */
            String prompt = "Nickname already taken";
            handleInvalidName(inputCommand, client, prompt);
        }
    }

    /**
     * Reconnects a client using the RMI framework. Sends back an error message if the client nickname is not present
     * in the list of disconnected players, otherwise sends the reconnection command to the game controller.
     *
     * @param inputCommand the command containing player information
     * @param client       an object implementing the VirtualViewRMI interface that represents the RMI client client
     */
    @Override
    public void reconnect(InputCommand inputCommand, VirtualViewRMI client) {
        String sender = inputCommand.getSender();
        try {
            //Restores the players as non-disconnected player
            server.restoreDisconnectedPlayer(sender);
            synchronized (mapsLock) {

                //Adds the player's VirtualView to the viewMap
                viewMap.put(sender, client);

                //Gets the executor assigned to the player, if present. In fact, if the player was previously connected
                //with Socket should be then able to reconnect with RMI and vice versa
                ExecutorService myExecutor = executorsMap.get(sender);
                if (myExecutor != null) {
                    myExecutor.execute(() -> {
                        try {

                            server.executeRMICommand(inputCommand);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                } else {
                    //Means that the player was previously connected with the socket technology, so his executor needs to be
                    //initialized
                    ExecutorService newExecutor = Executors.newSingleThreadExecutor();
                    executorsMap.put(sender, newExecutor);
                    newExecutor.execute(() -> {
                        try {
                            server.executeRMICommand(inputCommand);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });

                }
            }
        } catch (NotFoundException e) {

            //Sends an error message
            String prompt = "This nickname doesn't belong to a disconnected player";
            handleInvalidName(inputCommand, client, prompt);
        }
    }

    /**
     * Disconnects the player from this server and sends the disconnection message to the main server.
     *
     * @param inputCommand the command containing disconnection information
     */
    @Override
    public void disconnect(InputCommand inputCommand) {
        String nickname = inputCommand.getSender();
        if (nickname != null) {
            VirtualViewRMI client;
            synchronized (mapsLock) {
                client = viewMap.get(nickname);
                //If client is null means that another thread removed it.
                if (client != null) {
                    ExecutorService myExecutor = executorsMap.get(nickname);
                    if (myExecutor != null) {
                        myExecutor.execute(() -> {
                            //sends a disconnection command inside the controller
                            try {
                                server.executeRMICommand(inputCommand);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        });
                    }
                }
            }
        }
    }


    /**
     * Executes the provided InputCommand by identifying the sender and using a dedicated thread executor
     * to process the command asynchronously. The RMI command execution logic is managed by the associated server instance.
     *
     * @param inputCommand the command sent by the client to be executed.
     * @throws RemoteException if an error occurs during the remote method invocation.
     */
    @Override
    public void execute(InputCommand inputCommand) throws RemoteException {
        String nickname = inputCommand.getSender();
        synchronized (mapsLock) {
            ExecutorService myExecutor = executorsMap.get(nickname);
            if (myExecutor != null) {
                myExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(inputCommand);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }

    /**
     * Checks if a player with the given nickname is present in this server's client map.
     *
     * @param playerNickname the nickname of the player to search for
     * @return true if the player is found in the client map, false otherwise
     */
    @Override
    public boolean lookForPlayer(String playerNickname) {
        synchronized (mapsLock) {
            return viewMap.containsKey(playerNickname);
        }
    }


    /**
     * Sends an update to the specified receiver using the provided messageBean.
     * The method checks the internal mapping for the associated VirtualViewRMI instance
     * of the receiver, and if found, forwards the update to the client model.
     *
     * @param messageBean the message to be sent
     */
    public void sendUpdate(MessageBean messageBean) {

        // Check if the message is a poison pill or a disconnect instruction.
        if (messageBean.getPoison() != null && messageBean.getPoison() || messageBean.getDisconnect() != null && messageBean.getDisconnect()) {

            // Player is being disconnected either by a poison pill or an explicit disconnect.
            String nickname = messageBean.getReceiver();


            VirtualViewRMI virtualViewRMI = null;
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY);
            messageBean.setPrompt("You have been disconnected from RMI server");
            messageBean.setStatusCode(StatusCode.OK);
            synchronized (mapsLock) {

                virtualViewRMI = findVirtualViewForReceiver(messageBean.getReceiver());

                // Remove the client from an active map.
                viewMap.remove(nickname);

                //Removes the executor from the map only if the player needs to be disconnected permanently(poison)
                if (messageBean.getPoison() != null && messageBean.getPoison()) {
                    ExecutorService myExecutor = executorsMap.get(nickname);
                    executorsMap.remove(nickname);
                    if (myExecutor != null) myExecutor.shutdownNow();
                }
            }
            // If the client's client was found, send the disconnection message.
            if (virtualViewRMI != null) {
                try {
                    virtualViewRMI.updateViewModel(messageBean);
                } catch (RemoteException e) {

                    //No further crash handling is needed
                    logger.debug(e);
                }
            } else logger.debug("VirtualView is null");
        } else {

            // This is a regular update message.
            VirtualViewRMI virtualViewRMI;
            synchronized (mapsLock) {
                virtualViewRMI = findVirtualViewForReceiver(messageBean.getReceiver());
            }
            if (virtualViewRMI != null) {
                try {
                    virtualViewRMI.updateViewModel(messageBean);
                } catch (RemoteException e) {
                    // If sending fails, the client has crashed.
                    //No further crash handling is needed, this task is executed by the PingThread
                    logger.debug("Player not found in the client map", e);
                }
            }
        }
    }

    /**
     * Finds the VirtualViewRMI instance associated with the given receiver.
     *
     * @param receiver the nickname of the client to find
     * @return the VirtualViewRMI instance for the receiver, or null if not found
     */
    private VirtualViewRMI findVirtualViewForReceiver(String receiver) {
        return viewMap.getOrDefault(receiver, null);
    }


    /**
     * Handles the scenario where a client attempts to use an invalid or already taken nickname.
     * This method notifies the client about the invalid nickname, prompts for a valid nickname,
     * and resets the client state to choose a new nickname.
     *
     * @param inputCommand the command sent by the client, containing the invalid nickname
     * @param client       the VirtualViewRMI instance representing the client's remote client
     */
    private void handleInvalidName(InputCommand inputCommand, VirtualViewRMI client, String prompt) {
        String nickname = inputCommand.getSender();
        MessageBean messageBean = new MessageBean(nickname);
        messageBean.setMessageId(inputCommand.getMessageId());
        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
        messageBean.setPrompt(prompt);

        //Sets the state on the client.
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
        try {
            client.updateViewModel(messageBean);
            logger.debug(nickname + " is an invalid nickname");
        } catch (RemoteException e) {
            logger.debug("A player chosen an invalid nickname, then crashed", e);
        }
    }


    /**
     * Handles the crash of a client by removing its references from the server's internal mappings,
     * shutting down its thread executor, and adding the player to {@link  Server} crashed players data structure.
     * This ensures that the server cleans up resources
     * associated with the crashed client.
     *
     * @param receiver the nickname of the client that crashed
     */
    private void handleCrash(String receiver) {
        /*
         * Sends a command to the controller associated with the client that crashed to notify it that.
         * For example, if a player crashes when he is participating in an active game, the controller activates
         * the "automatic mode" for that player.
         */
        InputCommand inputCommand = new InputCommand();
        inputCommand.setSender(receiver);
        inputCommand.setCommand(CommandName.DIS);
        try {
            server.executeRMICommand(inputCommand);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Periodically pings all connected RMI clients to check their availability.
     * If a client does not respond (throws a RemoteException), it is considered crashed
     * and the server handles the disconnection accordingly.
     */
    class PingThread extends Thread {
        public void run() {
            while (true) {
                synchronized (mapsLock) {
                    ConcurrentHashMap<String, VirtualViewRMI> copy = new ConcurrentHashMap<>(viewMap);
                    for (String nick : copy.keySet()) {
                        try {
                            VirtualViewRMI client = copy.get(nick);
                            if (client != null) client.ping();
                        } catch (RemoteException e) {

                            //The player crashed or decided to close the application of the client
                            ExecutorService myExecutor = executorsMap.get(nick);
                            if (myExecutor != null) {
                                myExecutor.execute(() -> {
                                    try {
                                        VirtualViewRMI client = viewMap.get(nick);

                                        //Double-checks the crash of the player, it's necessary to avoid race
                                        //conditions. This time the check is done using the threadExecutor dedicated
                                        //to the player
                                        if (client != null) client.ping();
                                    } catch (RemoteException ex) {

                                        //The lock on mapsLock is not inherited by the Executor: it's necessary
                                        //to acquire it again.
                                        synchronized (mapsLock) {
                                            viewMap.remove(nick);
                                        }
                                        logger.debug("Player " + nick + " crashed");
                                        handleCrash(nick);
                                    }
                                });
                            }

                        }
                    }
                }
                try {
                    Thread.sleep(PING_THREAD_WAIT_MILLS);
                } catch (InterruptedException e) {
                    logger.debug("Ping thread interrupted", e);
                }
            }
        }
    }

}
