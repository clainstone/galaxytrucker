package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.networkrmi.ServerRMI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * this class creates a ServerSocket.
 * Manages TCP connections on a specified port.
 */

public class SocketServer implements VIrtualServerSocket {
    private static final Logger logger = LogManager.getLogger(ServerRMI.class);
    private Server server;
    private Object lock2 = new Object();
    private Object lock = new Object();
    private HashMap<String, SocketClientHandler> players_map;
    private List<SocketClientHandler> clients = new ArrayList<>();
    private ServerSocket listenSocket;
    private ConcurrentHashMap<String, ExecutorService> executorsMap;
    private HashMap<String, SocketClientHandler> Map_of_clients_handler;
    private boolean CouldBeforlanded = false;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * the SocketServer constructor creates the ServerSocket, the PlayersMap and the nick_of_Players in the game
     *
     * @param server it's the main server, it has all the common commands shared between RMI and Socket.
     * @param port   the port used to communicate with the server.
     * @throws IOException
     */
    public SocketServer(Server server, int port) throws IOException {
        this.executorsMap = new ConcurrentHashMap<>();
        this.players_map = new HashMap<>();
        this.server = server;
        this.listenSocket = new ServerSocket(port);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * the run method is a method called inside the SOCKET setup and it creates the Reader and the Writer Stream of the server and the SocketClientHandler each time
     * a client Socket tries to connect with the server
     * then it creates a new thread that executes the handler.runVirtualView() method that handles the client just accepted.
     *
     * @throws IOException
     */
    public void run() throws IOException {
        Socket clientSocket = null;

        while ((clientSocket = this.listenSocket.accept()) != null) {
            ObjectInputStream Reader = new ObjectInputStream(clientSocket.getInputStream());
            ObjectOutputStream Writer = new ObjectOutputStream(clientSocket.getOutputStream());
            SocketClientHandler handler = new SocketClientHandler(this, server, Reader, Writer);
            new Thread(() -> {
                try {
                    handler.runVirtualView();
                } catch (IOException e) {
                    if (!handler.getTriestodisconnect() && !CouldBeforlanded) {
                        System.out.println("player " + handler.getNickname() + " crashed");
                        handler.handleCrash();
                    }
                }
            }).start();
        }
    }

    /**
     * Reconnects a client. Sends back an error message if the client nickname is not present
     * in the list of disconnected players, otherwise sends the reconnection command to the game controller.
     *
     * @param inputCommand the command containing player information
     * @param client       an object implementing the VirtualViewRMI interface that represents the RMI client client
     */
    public void reconnect(InputCommand inputCommand, SocketClientHandler client) {
        this.CouldBeforlanded = false;
        String sender = inputCommand.getSender();
        try {
            //Restores the players as non-disconnected player
            server.restoreDisconnectedPlayer(sender);
            synchronized (lock) {

                players_map.put(sender, client);

                //Gets the executor assigned to the player, if present. In fact, if the player was previously connected
                //with Socket should be then able to reconnect with RMI and vice versa
                ExecutorService myExecutor = executorsMap.get(sender);
                if (myExecutor != null) {
                    myExecutor.execute(() -> {
                        try {
                            server.executeCommand(inputCommand);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                } else {
                    ExecutorService newExecutor = Executors.newSingleThreadExecutor();
                    executorsMap.put(sender, newExecutor);
                    newExecutor.execute(() -> {
                        try {
                            server.executeCommand(inputCommand);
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
     * this method is called when the client sends the DIS command, and it removes the nickname associated with the command just sent
     *
     * @param command
     * @throws IOException
     */
    public void disconnect(InputCommand command) throws IOException {
        this.CouldBeforlanded = false;
        String Client = command.getSender();
        if (Client != null) {
            synchronized (lock) {
                SocketClientHandler handler22 = players_map.get(Client);
                //If client is null means that another thread removed it.
                if (handler22 != null) {
                    ExecutorService myExecutor = executorsMap.get(Client);
                    if (myExecutor != null) {
                        myExecutor.execute(() -> {
                            //sends a disconnection command inside the controller
                            try {
                                server.executeCommand(command);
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
     * this method searchs for a nickname inside the PlayersMap, if found it returns true, false otherwise
     *
     * @param nickname
     * @return
     */
    public boolean lookforPlayer(String nickname) {
        synchronized (lock) {
            return players_map.containsKey(nickname);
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
        if (messageBean.getPoison() != null && messageBean.getPoison()) {
            this.CouldBeforlanded = true;
        }
        // Check if the message is a poison pill or a disconnect instruction.
        if (messageBean.getPoison() != null && messageBean.getPoison() || messageBean.getDisconnect() != null && messageBean.getDisconnect()) {
            // Player is being disconnected either by a poison pill or an explicit disconnect.
            String nickname = messageBean.getReceiver();
            SocketClientHandler handler2 = null;
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY);
            messageBean.setPrompt("You have been disconnected from Socket server");
            synchronized (lock) {

                handler2 = findVirtualViewForReceiver(messageBean.getReceiver());

                // Remove the client from an active map.
                players_map.remove(nickname);

                //Removes the executor from the map only if the player needs to be disconnected permanently(poison)
                if (messageBean.getPoison() != null && messageBean.getPoison()) {
                    ExecutorService myExecutor = executorsMap.get(nickname);
                    executorsMap.remove(nickname);
                    if (myExecutor != null) myExecutor.shutdownNow();
                }
            }
            // If the client's client was found, send the disconnection message.
            if (handler2 != null) {
                try {
                    handler2.updateViewModel(messageBean);
                } catch (RemoteException e) {

                    //No further crash handling is needed
                    logger.debug(e);
                } catch (IOException e) {
                    handler2.handleCrash();
                }
            } else logger.debug("VirtualView is null");
        } else {

            // This is a regular update message.
            SocketClientHandler handler3;
            synchronized (lock) {
                handler3 = findVirtualViewForReceiver(messageBean.getReceiver());
            }
            if (handler3 != null) {
                try {
                    handler3.updateViewModel(messageBean);
                } catch (IOException e) {
                    // If sending fails, the client has crashed.
                    //No further crash handling is needed, this task is executed by the PingThread
                    logger.debug("Player not found in the client map");
                }
            }
        }
    }

    /**
     * this method handles the case where a player tries to connect with a nickname already used and present in a game.
     *
     * @param inputCommand command sent by the player
     * @param client       client's handler to be notified with the message
     * @param prompt       the invalid nickname message
     */
    private void handleInvalidName(InputCommand inputCommand, SocketClientHandler client, String prompt) {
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
            logger.debug("A player chosen an invalid nickname, then crashed");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private SocketClientHandler findVirtualViewForReceiver(String receiver) {
        return players_map.getOrDefault(receiver, null);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * the connect method is executed when the Client command is CONN and creates a new thread that makes the command processed by the server only if the nickname has never been inserted before
     *
     * @param command
     * @throws IOException
     */
    @Override
    public void connect(InputCommand command, SocketClientHandler client) throws IOException {
        this.CouldBeforlanded = false;
        String sender = command.getSender();
        boolean nicknameExists = server.lookUpForName(sender);

        if (nicknameExists) {
            String prompt = "Nickname already taken";
            handleInvalidName(command, client, prompt);
            return;
        }
        synchronized (lock) {
            if (players_map.containsKey(sender)) {
                nicknameExists = true;
            } else {
                players_map.put(sender, client);
                //Assign an executor to this player
                executorsMap.put(sender, Executors.newSingleThreadExecutor());
                ExecutorService myExecutor = executorsMap.get(sender);
                myExecutor.execute(() -> {
                    try {
                        server.executeCommand(command);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        if (nicknameExists) {
            String prompt = "Nickname already taken";
            handleInvalidName(command, client, prompt);
        }
    }

    public HashMap<String, SocketClientHandler> getPlayers_map() {
        return players_map;
    }

    /**
     * setter method for the PlayerMap, it is executed inside the handler when the player sends the CONN command and it updates the players_map with the Client's nickname and the handler associated
     *
     * @param nickname
     * @param socketClientHandler
     */
    @Override
    public void setPlayersMap(String nickname, SocketClientHandler socketClientHandler) {
        players_map.put(nickname, socketClientHandler);
    }

    @Override
    public void execute(InputCommand command) {

    }
}
