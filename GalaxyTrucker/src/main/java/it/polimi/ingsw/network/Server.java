package it.polimi.ingsw.network;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.networkSocket.SocketServer;
import it.polimi.ingsw.network.networkrmi.ServerRMI;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Is the main server that manages messages coming from and to the Clients.
 * It actually does not implement any kind of network code (as in RMI or Socket), but instead creates two specific servers, from which it receives the inputs, and to which it sends the outputs.
 *
 * @author Daniele Panza
 */
public class Server {
    private static final String SERVER_NAME = "Server";
    private static Logger logger = LogManager.getLogger(Server.class);
    private final ReentrantLock DATALOCK = new ReentrantLock();
    private SocketServer socketServer;
    private ServerRMI serverRMI;
    private ConcurrentHashMap<GameController, ArrayList<String>> controllerToPlayers;
    private ConcurrentHashMap<String, Controller> playerToControllers;
    private CopyOnWriteArrayList<String> disconnectedPlayers;
    private LobbyController lobbyController;
    private ConcurrentHashMap<String, NetworkTechnology> networkTechnologies;


/*================================CONSTRUCTORS AREA==================================*/
    public Server(int port, String rmiIp) throws IOException {
        initializeCollections();
        initializeLobbyController();
        setupRMIServer(port, rmiIp);
        setupSOCKETServer(port + 1);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static void main(String[] args) throws IOException {
        int port;
        if (args.length == 0) {
            System.out.println("No port specified");
            return;
        } else if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
                Server server = new Server(port, null);
            } catch (NumberFormatException e) {
                System.out.println("Port must be a number");
                return;
            }

        } else if (args.length == 2) {
            try {
                port = Integer.parseInt(args[0]);
                Server server = new Server(port, args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Port must be a number");
            }
        }
    }

    /**
     * Performs actions on the model or lobbies while waiting for the game to start.
     *
     * @param inputCommand the command to be executed
     */
    public void executeCommand(InputCommand inputCommand) throws IOException {
        String sender = inputCommand.getSender();
        Controller controller;
        boolean nicknameTaken = false;

        // Register a new player if needed
        synchronized (DATALOCK) {
            //if the player has no entries of his nickname in the server and wants to connect
            if (inputCommand.getCommand().equals(CommandName.CONN) && !playerToControllers.containsKey(sender) && !disconnectedPlayers.contains(sender)) {
                logger.debug("Player was not found, now is inserted in the list. " + "Command:" + inputCommand.getCommand());

                //When the players connect, the lobbyController is the first controller to receive the message
                playerToControllers.put(sender, lobbyController);
                System.out.println(sender + " is now inserted into the list.");
            }

            //if the player has an entry of the chosen nickname in the server and wants to connect
            else if (inputCommand.getCommand().equals(CommandName.CONN) && (playerToControllers.containsKey(sender) || disconnectedPlayers.contains(sender))) {
                logger.debug("Player:" + inputCommand.getSender() + " can't connect because his nickname is not unique");
                nicknameTaken = true;
            }

        }
        if (nicknameTaken) {
            //If the nickname is taken, the player should have the opportunity to choose another one
            MessageBean messageBean = new MessageBean(inputCommand.getSender());
            messageBean.setMessageId(inputCommand.getMessageId());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            //The player needs to execute again the connection command
            messageBean.setPoison(true);
            messageBean.setPrompt("Invalid nickname");
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
            messageBean.setReceiver(inputCommand.getSender());

            //Sends the update to the player
            sendLobbyUpdate(messageBean);

        } else {
            controller = playerToControllers.get(sender);
            if (controller != null) controller.acceptMessage(inputCommand);
            else logger.debug("Controller not found in executeCommand");
        }
    }

    /**
     * Sends an update to a player that is still in lobby.
     *
     * @param messageBean the message containing the details of the update to be sent,
     *                    including the receiver information.
     */
    public void sendLobbyUpdate(MessageBean messageBean) throws IOException {

        String receiver = messageBean.getReceiver();
        if (serverRMI != null && serverRMI.lookForPlayer(receiver)) {
            if (serverRMI.lookForPlayer(receiver)) {
                ServerRMI serverRMI1 = (ServerRMI) serverRMI;
                serverRMI1.sendUpdate(messageBean);
            }
        } else if (socketServer != null && socketServer.lookforPlayer(receiver)) {
            if (socketServer.lookforPlayer(receiver)) {
                socketServer.sendUpdate(messageBean);
            }
        }
    }

    /**
     * Sends a message update to one or more players in the game based on message properties:
     * 1. Disconnect messages - sent only to the player being disconnected
     * 2. Regular game updates - sent either to all players or a specific player
     *
     * @param messageBean    the message to be sent.
     * @param gameController the game controller associated with the players who should receive the message
     */
    public void sendUpdate(MessageBean messageBean, GameController gameController) {
        //If the disconnect flag is true and if the receiver is not null means that only the sender of the message needs to be disconnected, so
        //the message doesn't need to be sent to every player in that game
        if (messageBean.getDisconnect() != null && messageBean.getDisconnect()) {

            //In this case the receiver is only the player that needs to be disconnected.
            //The value of "receiver", in this case, is set inside the controller because this message should not
            // arrive to every player
            String receiver = messageBean.getPrivateInfoReceiver();
            if (receiver != null) {
                // If it's an explicit disconnect, record it in the main server.

                addDisconnectedPlayer(receiver);
                //Sends the disconnection command only to the player to be disconnected
                sendToSinglePlayer(receiver, messageBean);
            } else {

                //A disconnection command sent by the controller should specify the player to disconnect
                logger.error("Receiver of a disconnection message can't be null");
                throw new RuntimeException("Receiver of a disconnection message can't null");
            }
        } else {
            String receiver = messageBean.getReceiver();
            if (receiver == null) {

                //Means that no explicit receiver has been indicated in the game controller. So every player in that
                //game should receive this message.
                sendToEveryPlayer(gameController, messageBean);
            } else {

                //Means that the game controller set the receiver. So only that player should receive the message
                sendToSinglePlayer(receiver, messageBean);
            }
        }
    }

    /**
     * Sends a message to a single player via either RMI or Socket connection.
     *
     * @param receiver    the nickname of the player to receive the message
     * @param messageBean the message to be sent to the player
     */
    public void sendToSinglePlayer(String receiver, MessageBean messageBean) {
        if (serverRMI.lookForPlayer(receiver)) {
            serverRMI.sendUpdate(messageBean);
        }
        if (socketServer.lookforPlayer(receiver)) {
            socketServer.sendUpdate(messageBean);
        }
    }

    /**
     * Starts a new game session with the specified players and game type.
     *
     * @param players list of player names participating in the game
     * @param isTrial whether this is a trial game
     */
    public void startGame(ArrayList<String> players, boolean isTrial) throws JsonProcessingException {
        // Create a command with game attributes
        ArrayList<String> attributesList = createGameAttributesList(players, isTrial);
        InputCommand inputCommand = new InputCommand();
        inputCommand.setAttributes(String.join(" ", attributesList)
        );
        manageGameSession(players, inputCommand);
    }

    /**
     * Processes incoming game messages and takes appropriate actions based on the message content.
     * This method handles game-related updates or removes all player occurrences for a game controller
     * when a poison message is received.
     *
     * @param messageBean    the message containing details about the action to be updated to players
     * @param gameController the game controller associated with the players sending this message.
     */
    public void processGameMessages(MessageBean messageBean, GameController gameController) {
        if (messageBean.getPoison() != null && messageBean.getPoison()) {
            synchronized (DATALOCK) {
                ArrayList<String> players = controllerToPlayers.get(gameController);
                sendUpdate(messageBean, gameController);
                if (players != null) {
                    for (String player : players) {
                        removePlayerOccurences(player);
                    }
                }
                controllerToPlayers.remove(gameController);
            }
            return;
        } else sendUpdate(messageBean, gameController);


    }

    /**
     * Adds a player's name to the list of disconnected players.
     *
     * @param player the name of the player to be added to the disconnected players list
     */
    public void addDisconnectedPlayer(String player) {
        synchronized (DATALOCK) {
            if (!disconnectedPlayers.contains(player)) {
                disconnectedPlayers.add(player);
            } else throw new RuntimeException("Player already in disconnected players list");
        }
    }

    /**
     * Removes the player from the list of disconnected players if found, throws an exception if the player's nickname
     * is not present in the list of disconnected players
     *
     * @param player the player nickname to restore
     * @throws NotFoundException if the given nickname is not present in the list of disconnected players.
     */
    public void restoreDisconnectedPlayer(String player) throws NotFoundException {
        synchronized (DATALOCK) {
            if (disconnectedPlayers.contains(player)) {
                disconnectedPlayers.remove(player);
            } else {
                throw new NotFoundException("Player with that nickname was not disconnected");
            }
        }
    }

    /**
     * Removes a player's name from the list of disconnected players.
     *
     * @param player the name of the player to be removed from the disconnected players list
     */
    public void removeCrashedPlayer(String player) {
        synchronized (DATALOCK) {
            disconnectedPlayers.remove(player);
        }
    }

    /**
     * Removes any occurrences of the specified player from the player-to-controller mapping.
     * This method ensures thread safety by synchronizing on the mapsLock object.
     *
     * @param player the name of the player whose occurrences are to be removed
     */
    public void removePlayerOccurences(String player) {
        synchronized (DATALOCK) {
            playerToControllers.remove(player);
            disconnectedPlayers.remove(player);
        }
    }

    /**
     * Checks whether a player is already registered in this server, in particular:
     * - if the player is participating in a game or is subscribed to a lobby
     * - if the player has crashed.
     *
     * @param player the player whom to perform the check
     * @return true if that player nickname has been found in server's data structures, false otherwise.
     */
    public boolean lookUpForName(String player) {
        synchronized (DATALOCK) {
            return playerToControllers.containsKey(player) || disconnectedPlayers.contains(player);
        }
    }

/*================================GETTERS AREA==================================*/
    public SocketServer getSocketServer() {
        return socketServer;
    }

    public ReentrantLock getDATALOCK() {
        return DATALOCK;
    }

    /**
     * initializes the maps who associate players with controller and
     * the list of disconnected players.
     */
    private void initializeCollections() {
        controllerToPlayers = new ConcurrentHashMap<>();
        playerToControllers = new ConcurrentHashMap<>();
        disconnectedPlayers = new CopyOnWriteArrayList<>();
    }

    /**
     * Sets up the SOCKET server by initializing the SocketServer class with the specified port number
     * and starting its execution.
     *
     * @param port the port number on which the socket server will listen for incoming connections
     * @throws IOException if an I/O error occurs during the initialization or execution of the socket server
     */
    private void setupSOCKETServer(int port) throws IOException {
        socketServer = new SocketServer(this, port);
        socketServer.run();

    }

    /**
     * Sets up the RMIserver by creating an instance of the RMI server.
     *
     * @param port the port number on which the RMI registry is to be created and bound
     */
    private void setupRMIServer(int port, String rmiIp) {
        try {
            if (rmiIp != null) {
                System.setProperty("java.rmi.server.hostname", rmiIp);
            }
            ServerRMI server = new ServerRMI(this);
            VirtualServerRMI stub = (VirtualServerRMI) UnicastRemoteObject.exportObject(server, 0);
            Registry registry = LocateRegistry.createRegistry(port);
            registry.rebind(SERVER_NAME, stub);
            System.out.println("Server bound.");
            this.serverRMI = server;
        } catch (RemoteException e) {
            logger.error("RMI server setup failed", e);
        }
    }

    /**
     * initializes lobby controller, which manages the lobbies present in the game.
     */
    private void initializeLobbyController() {
        lobbyController = new LobbyController(this);
    }

    /**
     * Sends a message to all players associated with the specified game controller.
     * For each player, attempts to send the message via either RMI or Socket connection.
     *
     * @param gameController the controller whose associated players should receive the message
     * @param messageBean    the message to be sent to all players, receiver will be set for each player
     */
    private void sendToEveryPlayer(GameController gameController, MessageBean messageBean) {
        ArrayList<String> players;
        synchronized (DATALOCK) {

            //List of players associated with that gameController
            players = controllerToPlayers.get(gameController);
        }
        if (players != null) {

            //Every player associated with that game controller will receive the message
            for (String player : players) {

                //Set the receiver of the message to the player associated with the game controller
                messageBean.setReceiver(player);
                if (serverRMI.lookForPlayer(player)) {
                    serverRMI.sendUpdate(messageBean);
                }
                if (socketServer.lookforPlayer(player)) {
                    socketServer.sendUpdate(messageBean);
                }
            }
        } else {
            logger.debug("This controller has been powered off");
        }
    }

    /**
     * Manages the lifecycle of a game session including controller setup,player registration.
     *
     * @param players list of player names participating in the game
     */
    private void manageGameSession(ArrayList<String> players, InputCommand inputCommand) throws JsonProcessingException {
        GameController gameController = new GameController(this);
        registerPlayersWithController(gameController, players);
        gameController.start(inputCommand);
    }

    /**
     * Registers the game controller with players and vice versa.
     *
     * @param gameController the game controller
     * @param players        list of player names
     */
    private void registerPlayersWithController(GameController gameController, ArrayList<String> players) {

        synchronized (DATALOCK) {
            controllerToPlayers.put(gameController, players);
            for (String player : players) {
                playerToControllers.put(player, gameController);
            }
        }
    }

    /**
     * Creates a list of game attributes based on the players participating in the game
     * and whether the game is a trial session or not.
     *
     * @param players a list of player names participating in the game
     * @param isTrial a boolean flag indicating if the game is a trial session
     * @return an ArrayList of strings containing game attributes to be passed to the game to be initialized
     */
    private ArrayList<String> createGameAttributesList(List<String> players, boolean isTrial) {
        ArrayList<String> attributesList = new ArrayList<>();
        attributesList.add(isTrial ? "true" : "false");

        if (players.size() == 2) {
            attributesList.add(players.get(0));
            attributesList.add(players.get(1));
        }
        if (players.size() == 3) {
            attributesList.add(players.get(0));
            attributesList.add(players.get(1));
            attributesList.add(players.get(2));
        }
        if (players.size() == 4) {
            attributesList.add(players.get(0));
            attributesList.add(players.get(1));
            attributesList.add(players.get(2));
            attributesList.add(players.get(3));
        }
        if (players.size() >= 5) {
            logger.error("Invalid number of players: " + players.size());
        }
        return attributesList;
    }


}
