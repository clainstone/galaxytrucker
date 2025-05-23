package it.polimi.ingsw.network.networkrmi;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.VirtualSpecificServer;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
    private static final int PING_THREAD_WAIT_MILLS = 1000;
    private final Server server;
    private final Object mapsLock = new Object();
    private final PingThread pingThread;
    private final ConcurrentHashMap<String, VirtualViewRMI> viewMap;
    private final ConcurrentHashMap<String, ExecutorService> executorsMap;

    /**
     * Creates a new ServerRMI instance that manages messages coming from and to the clients that use RMI.
     *
     * @param server
     * @throws RemoteException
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
     * @param client       an object implementing the VirtualViewRMI interface that represents the RMI client view
     */
    @Override
    public void connect(InputCommand inputCommand, VirtualViewRMI client) {
        String sender = inputCommand.getSender();
        boolean nicknameExists = server.lookUpForName(sender);

        if (nicknameExists) {
            handleInvalidName(inputCommand, client);
            return;
        }

        synchronized (mapsLock) {

            // Double-check if the client was added by another thread in the meantime
            if (viewMap.containsKey(sender)) {
                nicknameExists = true;
            } else {
                viewMap.put(sender, client);

                //Assign an executor to this player
                ExecutorService clientExecutor = Executors.newSingleThreadExecutor();
                executorsMap.put(sender, clientExecutor);

                //Execute the connect command as a runnable assigned to the player executor
                clientExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(inputCommand);
                    } catch (JsonProcessingException e) {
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
            handleInvalidName(inputCommand, client);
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
        VirtualViewRMI client;
        synchronized (mapsLock) {
            client = viewMap.get(nickname);

            //If client is null means that another thread removed it.
            if (client != null) {
                ExecutorService myExecutor = executorsMap.get(nickname);
                if (myExecutor != null) {
                    myExecutor.execute(() -> {
                        //sends disconnection command inside the controller
                        try {
                            server.executeRMICommand(inputCommand);
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    });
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
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }

    /**
     * Checks if a player with the given nickname is present in this server's view map.
     *
     * @param playerNickname the nickname of the player to search for
     * @return true if the player is found in the view map, false otherwise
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
     * of the receiver, and if found, forwards the update to the view model.
     *
     * @param messageBean the message to be sent
     */
    public void sendUpdate(MessageBean messageBean) {

        if (messageBean.getPoison() != null && messageBean.getPoison()) {

            //If the message bean is poisoned, disconnect the player to whom the message bean is directed
            String nickname = messageBean.getReceiver();
            VirtualViewRMI virtualViewRMI = null;
            messageBean.setPrompt("You have been disconnected from RMI server");
            synchronized (mapsLock) {

                //Send that message to the player
                virtualViewRMI = findVirtualViewForReceiver(messageBean.getReceiver());

                //Removes all occurences of that player
                viewMap.remove(nickname);
                ExecutorService myExecutor = executorsMap.get(nickname);
                executorsMap.remove(nickname);
                if (myExecutor != null) myExecutor.shutdownNow();
            }
            if (virtualViewRMI != null) {
                try {
                    virtualViewRMI.updateViewModel(messageBean);
                } catch (RemoteException e) {

                    //In this case, even if that player crashed, it's not necessary to handle his crash, because
                    //the player should be disconnected anyway.
                    logger.debug(e);
                }
            } else logger.debug("VirtualView is null");
        }
        else {

            //Sends the update to the player virtual view
            VirtualViewRMI virtualViewRMI;
            synchronized (mapsLock) {
                virtualViewRMI = findVirtualViewForReceiver(messageBean.getReceiver());
            }
            if (virtualViewRMI != null) {
                try {
                    virtualViewRMI.updateViewModel(messageBean);
                } catch (RemoteException e) {
                    logger.debug(e);
                    handleCrash(messageBean.getReceiver());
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
     * @param client       the VirtualViewRMI instance representing the client's remote view
     */
    private void handleInvalidName(InputCommand inputCommand, VirtualViewRMI client) {
        String nickname = inputCommand.getSender();
        MessageBean messageBean = new MessageBean(nickname);
        messageBean.setPrompt("Invalid nickname, is already taken. Please try again.");

        //Sets the state on the client.
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
        try {
            client.updateViewModel(messageBean);
            logger.debug(nickname + " is an invalid nickname");
        } catch (RemoteException e) {
            logger.debug("A player chosen an already taken nickname, then crashed");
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

        server.addCrashedPlayer(receiver);
        synchronized (mapsLock) {
            viewMap.remove(receiver);
            ExecutorService myExecutor = executorsMap.get(receiver);
            executorsMap.remove(receiver);
            if (myExecutor != null) {

                /*
                 * Sends a command to the controller associated with the client that crashed to notify it that.
                 * For example, if a player crashes when he is participating in an active game, the controller activates
                 * the "automatic mode" for that player.
                 */
                InputCommand inputCommand = new InputCommand();
                inputCommand.setSender(receiver);
                inputCommand.setCommand(CommandName.CRASH);
                myExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(inputCommand);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                    myExecutor.shutdownNow();
                });
            }
            logger.debug("Player " + receiver + " has crashed");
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
                            client.ping();
                        } catch (RemoteException e) {

                            //The player crashed or decided to close the application of the client
                            handleCrash(nick);
                        }
                    }
                }
                try {
                    Thread.sleep(PING_THREAD_WAIT_MILLS);
                } catch (InterruptedException e) {
                    logger.debug("Ping thread interrupted");
                }
            }
        }
    }

}
