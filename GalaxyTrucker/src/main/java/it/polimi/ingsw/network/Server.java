package it.polimi.ingsw.network;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.networkrmi.ServerRMI;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantLock;


/*Fino a quando la partita non finisce bisogna memorizzare i nomi dei giocatori in qualche modo,
anche di quelli disconnessi. Quando un player si disconnette(se é entrato in gioco) il suo nome viene aggiunto alla lista dei player
disconnessi, non bisogna levarlo da nessuna mappa(viene levato solo se era in lobby), altrimenti come farebbe a sapere qual'é il game(gameController) in cui
stava giocando. Se quel player si riconnette(sia da socket che RMI) si elimina il suo nick dalla lista dei player disconnessi. Per ora é trascurato il
problema delle password
*/

/**
 * Is the main server that manages messages coming from and to the Clients.
 * It actually does not implement any kind of network code (as in RMI or Socket), but instead creates two specific servers, from which it receives the inputs, and to which it sends the outputs.
 *
 * @author Daniele Panza
 */
public class Server {
    // Extracted constants
    private static final int RMI_REGISTRY_PORT = 1234;
    private static final String SERVER_NAME = "Server";

    // Class fields
    private final ReentrantLock mapsLock = new ReentrantLock();
    private ServerRMI serverRMI;
    private ConcurrentHashMap<GameController, ArrayList<String>> controllerToPlayers;
    private ConcurrentHashMap<String, Controller> playerToControllers;
    private CopyOnWriteArrayList<String> crashedPlayers;
    private LobbyController lobbyController;
    private ConcurrentHashMap<String, NetworkTechnology> networkTechnologies;

    private static Logger logger = LogManager.getLogger(Server.class);


    public static void main(String[] args) throws RemoteException {
        Server server = new Server();
    }

    public Server() throws RemoteException {
        initializeCollections();
        setupRMIServer();
        initializeLobbyController();
    }


    private void initializeCollections() {
        controllerToPlayers = new ConcurrentHashMap<>();
        playerToControllers = new ConcurrentHashMap<>();
        crashedPlayers = new CopyOnWriteArrayList<>();
    }

    private void setupRMIServer() {
        try {
            ServerRMI server = new ServerRMI(this);
            VirtualServerRMI stub = (VirtualServerRMI) UnicastRemoteObject.exportObject(server, 0);
            Registry registry = LocateRegistry.createRegistry(RMI_REGISTRY_PORT);
            registry.rebind(SERVER_NAME, stub);
            System.out.println("Server bound.");
            this.serverRMI = server;
        } catch (RemoteException e) {
            logger.error("RMI server setup failed", e);
        }
    }

    private void initializeLobbyController() {
        lobbyController = new LobbyController(this);
    }


    /**
     * Performs actions on the model,
     * or lobbies while waiting for the game to start.
     * It is performed exclusively for incoming messages via the RMI framework
     * @param inputCommand the command to be executed
     */
    public void executeRMICommand(InputCommand inputCommand) {
        String sender = inputCommand.getSender();
        Controller controller;
        boolean nicknameTaken=false;
        // Register new player if needed
        synchronized (mapsLock) {
            //if the player has no entries of his nickname in the server and wants to connect
            if (inputCommand.getCommand().equals(CommandName.CONNECT) && !playerToControllers.containsKey(sender) && !crashedPlayers.contains(sender)) {
                logger.debug("Player was not found, now is inserted in the list. " + "Command:" + inputCommand.getCommand());
                playerToControllers.put(sender, lobbyController);
            }
            //if the player has an entry of the chosen nickname in the server and wants to connect
            else if(inputCommand.getCommand().equals(CommandName.CONNECT) && (playerToControllers.containsKey(sender) || crashedPlayers.contains(sender))){
                logger.debug("Player:"+inputCommand.getSender()+"can't connect because his nickname is not unique");
                nicknameTaken=true;
            }
            controller = playerToControllers.get(sender);
        }
        if(nicknameTaken) {
            //If the nickname is taken the player should have the opportunity to choose another one
            MessageBean messageBean = new MessageBean(inputCommand.getSender());
            messageBean.setPoison(true);
            messageBean.setPrompt("Invalid nickname");
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
            serverRMI.sendUpdate(messageBean);
        }
       else if (controller != null) {
            controller.acceptMessage(inputCommand);
        } else {

            //This can happen when a player disconnects(so all other players were disconnected, cleaning up the context) but this player
            //was still able to send a message to the server.
            logger.debug("Controller not found in executeRMICommand");
        }
    }

    /**
     * Sends an update to a player that is still in lobby.
     *
     * @param messageBean the message containing the details of the update to be sent,
     *                    including the receiver information.
     */
    public void sendLobbyUpdate(MessageBean messageBean) {
        String receiver = messageBean.getReceiver();
        if (serverRMI.lookForPlayer(receiver)) {
            ServerRMI serverRMI1 = (ServerRMI) serverRMI;
            serverRMI1.sendUpdate(messageBean);
        } else {
            //sendThroughSocket()
        }
    }

    /**
     * Sends an update to all players associated with a given game controller.
     * This method checks each player associated with the specified game controller
     * to see if they are using RMI technology.
     *
     * @param messageBean    the message containing the details of the update to be sent
     * @param gameController the game controller associated with the players to be updated
     */
    public void sendUpdate(MessageBean messageBean, GameController gameController) {
        ArrayList<String> players;
        synchronized (mapsLock) {
            players = controllerToPlayers.get(gameController);
        }
        if (players != null) {
            for (String player : players) {
                if (serverRMI.lookForPlayer(player)) {
                    serverRMI.sendUpdate(messageBean);
                }
                // else caso socket, ancora da fare.
            }
        } else {
            logger.debug("This controller has been powered off");
        }

    }

    /**
     * Starts a new game session with the specified players and game type.
     *
     * @param players list of player names participating in the game
     * @param isTrial whether this is a trial game
     */
    public void startGame(ArrayList<String> players, boolean isTrial) {
        // Create command with game attributes
        HashMap<String, String> attributesMap = createGameAttributesMap(players, isTrial);
        InputCommand inputCommand = new InputCommand();
        inputCommand.setAttributesMap(attributesMap);

        // Start game thread
        Thread gameThread = new Thread(() -> manageGameSession(players, inputCommand));
        gameThread.setName("GameSession-" + System.currentTimeMillis());
        gameThread.start();

    }

    /**
     * Manages the lifecycle of a game session including controller setup,
     * player registration and message handling.
     * @param players list of player names participating in the game
     */
    private void manageGameSession(ArrayList<String> players, InputCommand inputCommand) {
        LinkedBlockingQueue<InputCommand> inboundQueue = new LinkedBlockingQueue<>();
        LinkedBlockingQueue<MessageBean> outboundQueue = new LinkedBlockingQueue<>();
        GameController gameController = new GameController(inboundQueue, outboundQueue);
        gameController.start(inputCommand);
        // Register controller and players
        registerPlayersWithController(gameController, players);

        // Process messages from the game
        processGameMessages(outboundQueue, gameController);

    }

    /**
     * Registers the game controller with players and vice versa.
     *
     * @param gameController the game controller
     * @param players        list of player names
     */
    private void registerPlayersWithController(GameController gameController, ArrayList<String> players) {

        synchronized (mapsLock) {
            controllerToPlayers.put(gameController, players);
            for (String player : players) {
                playerToControllers.put(player, gameController);
            }
        }
    }

    /**
     * Processes messages coming from the game controller and sends updates.
     *
     * @param outboundQueue  the queue with messages from the game
     * @param gameController the game controller
     */
    private void processGameMessages(LinkedBlockingQueue<MessageBean> outboundQueue, GameController gameController) {
        try {
            while (true) {
                MessageBean messageBean = outboundQueue.take();
                if (messageBean.getPoison() != null && messageBean.getPoison()) {
                    synchronized (mapsLock) {
                        ArrayList<String> players = controllerToPlayers.get(gameController);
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
        } catch (InterruptedException e) {
            logger.error("Game session interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Creates a map of game attributes based on players and game type.
     *
     * @param players list of player names
     * @param isTrial whether this is a trial game
     * @return map of game attributes
     */
    private HashMap<String, String> createGameAttributesMap(List<String> players, boolean isTrial) {
        HashMap<String, String> attributesMap = new HashMap<>();
        attributesMap.put("isTrial", String.valueOf(isTrial));

        if (players.size() >= 2) {
            attributesMap.put("FirstPlayerNick", players.get(0));
            attributesMap.put("SecondPlayerNick", players.get(1));
        }
        if (players.size() >= 3) {
            attributesMap.put("ThirdPlayerNick", players.get(2));
        }
        if (players.size() >= 4) {
            attributesMap.put("FourthPlayerNick", players.get(3));
        }
        if (players.size() >= 5) {
            throw new IllegalStateException("Too many players");
        }
        return attributesMap;
    }


    /**
     * Adds a player's name to the list of crashed players.
     *
     * @param player the name of the player to be added to the crashed players list
     */
    public void addCrashedPlayer(String player) {
        synchronized (mapsLock) {
            crashedPlayers.add(player);
        }
    }

    /**
     * Removes a player's name from the list of disconnected players.
     *
     * @param player the name of the player to be removed from the disconnected players list
     */
    public void removeCrashedPlayer(String player) {
        synchronized (mapsLock) {
            crashedPlayers.remove(player);
        }
    }

    /**
     * Removes any occurrences of the specified player from the player-to-controller mapping.
     * This method ensures thread safety by synchronizing on the mapsLock object.
     *
     * @param player the name of the player whose occurrences are to be removed
     */
    public void removePlayerOccurences(String player) {
        synchronized (mapsLock) {
            playerToControllers.remove(player);
            crashedPlayers.remove(player);
        }
    }

    /**
     * Checks whether a given player's name exists in the player-to-controller mapping
     * or the list of disconnected players.
     *
     * @param player the name of the player to look up
     * @return false if the player is not mapped to any controller or is in the disconnected players list,
     * true otherwise
     */
    public boolean lookUpForName(String player) {
        synchronized (mapsLock) {
            return playerToControllers.containsKey(player) && !crashedPlayers.contains(player);
        }
    }


    public ReentrantLock getMapsLock() {
        return mapsLock;
    }


}
