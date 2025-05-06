package it.polimi.ingsw.network.networkrmi;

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
 * @author Daniele Panza
 */
public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {
    private Server server;
    private ConcurrentHashMap<String, VirtualViewRMI> viewMap;
    private ConcurrentHashMap<String, ExecutorService> executorsMap;
    private final Object mapsLock = new Object();
    private static final Logger logger = LogManager.getLogger(ServerRMI.class);

    public ServerRMI(Server server) throws RemoteException {
        this.server = server;
        viewMap = new ConcurrentHashMap<>();
        executorsMap = new ConcurrentHashMap<>();
    }

    /**
     * Connects a new client to the server using the RMI framework. This method maps the sender
     * of the input command to the corresponding client and initializes a dedicated thread executor
     * for the client. It also processes the given input command using the server's logic.
     *
     * @param inputCommand the command sent by the client
     * @param client       an object implementing the VirtualViewRMI interface that represents the RMI client view
     */
    @Override
    public void connect(InputCommand inputCommand, VirtualViewRMI client) {
        synchronized (mapsLock) {
            /*every player is associated with a single thread executor, that maintains an internal queue to handle
            submitted tasks
             */
            String sender = inputCommand.getSender();

            //Lookup for duplicate name in main server and in this server.
            if (!lookupForDuplicateNickname(sender) && !viewMap.containsKey(sender)) {
                logger.debug("Nickname not taken");
                viewMap.put(sender, client);

                //Assign an executor to this player
                executorsMap.put(inputCommand.getSender(), Executors.newSingleThreadExecutor());
                ExecutorService myExecutor = executorsMap.get(sender);
                myExecutor.execute(() -> {
                    server.executeRMICommand(inputCommand);
                });
            } else {
                sendInvalidNameMessage(inputCommand, client);
            }
        }
    }

    /**
     * Disconnects the player from this server and sends the disconnection message to the main server.
     * @param inputCommand the command containing disconnection information
     */
    @Override
    public void disconnect(InputCommand inputCommand) {
        String nickname = inputCommand.getSender();
        VirtualViewRMI client;
        synchronized (mapsLock) {
            client = viewMap.get(nickname);
            //If client is null means that someone else removed it.
            if (client != null) {
                viewMap.remove(nickname);
                ExecutorService myExecutor = executorsMap.get(nickname);
                if (myExecutor != null) {
                    executorsMap.remove(nickname);
                    myExecutor.execute(() -> {

                        //sends disconnection command inside the controller
                        server.executeRMICommand(inputCommand);
                        myExecutor.shutdown();
                    });
                }
            }
        }
        if (client != null) {
            notifyDisconnection(inputCommand, client);
        }
    }

    private void notifyDisconnection(InputCommand inputCommand, VirtualViewRMI client) {
        MessageBean messageBean = new MessageBean(inputCommand.getSender());
        messageBean.setPrompt("You have correctly disconnected from RMI server");
        sendUpdate(messageBean);
    }

    /**
     * Executes the provided InputCommand by identifying the sender and utilizing a dedicated thread executor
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
                    server.executeRMICommand(inputCommand);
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

        //A controller decided to disconnect this player
        if (messageBean.getPoison() != null && messageBean.getPoison()) {
            String nickname = messageBean.getReceiver();
            VirtualViewRMI virtualViewRMI = null;

            //create disconnection message (in this case the player didn't request a disconnection)
            MessageBean newMessageBean = new MessageBean(nickname);
            newMessageBean.setPrompt("Your game has ended, another player decided to disconnect.");
            synchronized (mapsLock) {

                //Send that message to the player
                virtualViewRMI = findVirtualViewForReceiver(newMessageBean.getReceiver());

                //Removes all occurences of that player
                viewMap.remove(nickname);
                ExecutorService myExecutor = executorsMap.get(nickname);
                executorsMap.remove(nickname);
                if (myExecutor != null) myExecutor.shutdown();
            }
            if (virtualViewRMI != null) {
                try {
                    virtualViewRMI.updateViewModel(newMessageBean);
                } catch (RemoteException e) {
                    logger.debug(e);
                    //in this case, even if that player crashed, it's not necessary to handle his crash.
                }
            }
        }

        //Normal update process
        else {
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
        return viewMap.containsKey(receiver) ? viewMap.get(receiver) : null;
    }


    /**
     * Checks in the main server if the provided nickname has already been used by another player.
     *
     * @param nickname the nickname to check for duplicates
     * @return true if the nickname is already in use, false otherwise
     */
    private boolean lookupForDuplicateNickname(String nickname) {
        return server.lookUpForName(nickname);
    }

    /**
     * Sends a message to the client indicating that the chosen nickname is invalid because it is already taken.
     * @param inputCommand the command containing details of the client and its chosen nickname
     * @param client       the remote object representing the client's view to which the message will be sent
     */
    private void sendInvalidNameMessage(InputCommand inputCommand, VirtualViewRMI client) {
        String nickname = inputCommand.getSender();
        MessageBean messageBean = new MessageBean(nickname);
        messageBean.setPrompt("Invalid nickname, is already taken. Please try again.");

        //Set again the state on the client.
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
        try {
            client.updateViewModel(messageBean);
            logger.debug(nickname + " is an invalid nickname");
        } catch (RemoteException e) {
            logger.debug("A player chosen an already taken nickname, then crashed");
        }
    }

    /**
     * Handles the crash of a client by removing its references from the server's internal mappings
     * and shutting down its thread executor. This ensures that the server cleans up resources
     * associated with the crashed client.
     *
     * @param receiver the nickname of the client that crashed
     */
    private void handleCrash(String receiver) {
        synchronized (mapsLock) {
            server.addCrashedPlayer(receiver);
            viewMap.remove(receiver);
            ExecutorService myExecutor = executorsMap.get(receiver);
            executorsMap.remove(receiver);
            if (myExecutor != null) myExecutor.shutdown();
        }
    }


}
