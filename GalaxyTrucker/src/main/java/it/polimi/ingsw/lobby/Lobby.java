package it.polimi.ingsw.lobby;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.CommandRegistry;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.utils.MyParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a singular Lobby. It is created by a player who is the first to join it.
 * He also decides the number of players for this Lobby (between 2 and 4).
 * When there is the right number of players in this Lobby, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 *
 * @author Daniele Panza
 */
public class Lobby {
    public static Logger logger = LogManager.getLogger(Lobby.class);
    private final LobbyController lobbyController;
    private final HashMap<String, PlayerStateName> stateMap = new HashMap<>();
    private final ArrayList<String> players = new ArrayList<>();
    private final int WAIT_TIME_BEFORE_START = 0;
    private Integer maxPlayers;
    private Boolean gameType;
    private boolean isOpen = false;
    private boolean gameCreation = false;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Creates a new lobby for the player who initiated it, setting him in the state
     * where he needs to choose the number of players, and if he desires to start(eventually) a trial game.
     *
     * @param lobbyController controller managing lobbies
     * @param inputCommand    command containing the information about the player creating the lobby
     */
    public Lobby(LobbyController lobbyController, InputCommand inputCommand) throws IOException {
        this.lobbyController = lobbyController;

        setPlayerNickName(inputCommand);

        MessageBean messageBean = new MessageBean(inputCommand.getSender());
        createCommandRegistry(messageBean);
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NUM_OF_PLAYERS);
        messageBean.setStatusCode(StatusCode.OK);
        messageBean.setMessageId(inputCommand.getMessageId());
        sendToAll(messageBean);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Registers a player to the lobby by processing the provided input command.
     * The player is placed in a "WAIT" state until all players have joined.
     * When the maximum number of players is reached, the game starts and the lobby is closed for new registrations.
     *
     * @param inputCommand the input command containing information such as the sender's details
     */
    public void registerPlayer(InputCommand inputCommand) throws IOException {

        //Adds the sender of the message to the lobby's data structure.
        stateMap.put(inputCommand.getSender(), PlayerStateName.WAIT);
        players.add(inputCommand.getSender());


        MessageBean messageBean = new MessageBean(inputCommand.getSender());

        //The player is put in the wait state until all players have joined
        messageBean.setPlayerStateName(PlayerStateName.WAIT);

        //Sends a different prompt depending on the number of players in the lobby
        if (players.size() < maxPlayers) {
            registerEvent(LogUtils.get(EventType.JOINED_LOBBY, ""), messageBean, inputCommand.getSender());
        } else {
            registerEvent(LogUtils.get(EventType.JOINED_LOBBY, "now the lobby is closed"), messageBean, inputCommand.getSender());
        }

        messageBean.setStatusCode(StatusCode.OK);
        messageBean.setMessageId(inputCommand.getMessageId());
        sendToAll(messageBean);


        logger.debug("Registering non host player " + inputCommand.getSender());
        if (players.size() == maxPlayers) {

            //Game creations starts
            gameCreation = true;
            isOpen = false;

            //Effectively starts the process of creating the game
            startGame();
        }
    }

    /**
     * Handles the selection of the number of players for the lobby. Validates the number
     * provided, ensures it is between the acceptable range, and updates the lobby state
     * accordingly. If the input is valid, the lobby is opened for player registration.
     * If the input is invalid, an appropriate prompt message is sent to the sender.
     *
     * @param inputCommand the input command containing the sender's details and the input data,
     *                     which is expected to be a number representing the desired number of players.
     */
    public void chooseNumOfPlayers(InputCommand inputCommand) throws IOException {
        if (maxPlayers == null) {
            MessageBean messageBean = new MessageBean(inputCommand.getSender());
            try {

                //0
                int num = Integer.parseInt(inputCommand.getAttributesList().get(0));

                //1
                gameType = MyParser.parseToBoolean(inputCommand.getAttributesList().get(1));


                if (num > 4 || num < 2) {
                    messageBean.setMessageId(inputCommand.getMessageId());
                    sendErrorMessage("The number of players must be between 2 and 4", messageBean);
                } else {
                    maxPlayers = num;
                    isOpen = true;
                    stateMap.put(inputCommand.getSender(), PlayerStateName.WAIT);
                    messageBean.setPlayerStateName(PlayerStateName.WAIT);
                    registerEvent(LogUtils.get(EventType.DECIDED_GAME, gameType ? "trial game" : "level two game", num), messageBean, inputCommand.getSender());
                    messageBean.setStatusCode(StatusCode.OK);
                    messageBean.setMessageId(inputCommand.getMessageId());
                    sendToAll(messageBean);
                }
            } catch (IndexOutOfBoundsException | JsonProcessingException | IllegalArgumentException e) {
                messageBean.setMessageId(inputCommand.getMessageId());
                sendErrorMessage("Invalid input", messageBean);
            }
        } else {
            throw new IllegalStateException("The number of players has already been chosen");
        }
    }

    /**
     * Handles the disconnection of a player from the lobby. The disconnection from a lobby is permanent, so this means
     * that the player is not considered as a part of the lobby after that the command is executed.
     *
     * @param inputCommand The command that triggered the disconnection containing the name of the player to disconnect
     */
    public void disconnect(InputCommand inputCommand) throws IOException {

        String nick = inputCommand.getSender();

        //Removes player from server data structures
        removePlayer(nick);

        //Sends the poison pill message to shut down the connection with that player
        MessageBean messageBean = new MessageBean(nick);
        messageBean.setReceiver(nick);
        messageBean.setPoison(true);
        messageBean.setStatusCode(StatusCode.OK);
        messageBean.setMessageId(inputCommand.getMessageId());

        //Sends this message only to the player to disconnect
        sendToSingle(messageBean);

        //Sends a message to all remaining players to notify them that a player disconnected
        MessageBean messageBean1 = new MessageBean();
        registerEvent(LogUtils.get(EventType.DISCONNECTED_LOBBY), messageBean1, nick);
        sendToAll(messageBean1);

        //If the disconnected player was the last in the lobby, removes any occurrence of the lobby from LobbyController mappings
        if (players.isEmpty()) {
            lobbyController.removeLobby(this);
        }
    }

/*================================GETTERS AREA==================================*/
    /**
     * Checks if the lobby has reached its maximum capacity of players.
     *
     * @return {@code true} if the number of players in the lobby is equivalent to the maximum allowed players,
     * otherwise {@code false}.
     */
    public boolean isFull() {
        return players.size() == maxPlayers;
    }

    /**
     * Checks if the lobby is open to registrations.
     *
     * @return {@code true} if the lobby is open, otherwise {@code false}
     */
    public boolean isOpen() {
        return isOpen;
    }

    public ArrayList<String> getPlayers() {
        return new ArrayList<>(stateMap.keySet());
    }

    /**
     * Determines if the lobby is in the setup phase.
     * The lobby is considered to be set up if there is exactly one player
     * and that player is in the state of choosing the number of players.
     *
     * @return {@code true} if the lobby has one player and the player's state is
     * {@code CHOOSE_NUM_OF_PLAYERS}, otherwise {@code false}.
     */
    public boolean isLobbySettingUp() {
        return players.size() == 1 && stateMap.get(players.getFirst()).equals(PlayerStateName.CHOOSE_NUM_OF_PLAYERS);
    }

    /**
     * Checks if the game is currently being created, this means that the last player registered in the lobby
     * was the one that reached the maximum number of players and the game has started.
     *
     * @return {@code true} if the game creation process is ongoing, otherwise {@code false}.
     */
    public boolean isGameBeingCreated() {
        return gameCreation;
    }

//*================================SETTERS AREA==================================*/
    /**
     * Sets the player's nickname and updates their initial state to {@code CHOOSE_NUM_OF_PLAYERS}.
     */
    private void setPlayerNickName(InputCommand inputCommand) {
        String playerNick = inputCommand.getSender();

        // Set the initial state for the player
        stateMap.put(playerNick, PlayerStateName.CHOOSE_NUM_OF_PLAYERS);

        //Sets the player inside the player list
        players.add(playerNick);
    }

    /**
     * Creates the command registry to be sent to the player and adds it to the message bean
     *
     * @param messageBean the message to modify with the newly created command registry
     */
    private void createCommandRegistry(MessageBean messageBean) {
        CommandRegistry commandRegistry = new CommandRegistry();

        //Creates the corresponding command
        CommandDefinition commandDefinition = new CommandDefinition(CommandName.CHOOSE, "<num_of_players> <trial_game>(true|false)>", "choose game");

        //Adds the command to his registry
        commandRegistry.addCommand(commandDefinition);

        //Adds the registry to the message bean
        messageBean.setCommandRegistry(commandRegistry);
    }

    /**
     * Sends the provided {@link MessageBean} to all players currently in the lobby.
     * The method sets the receiver of the message to each player's nickname and delegates
     * the actual sending to the {@link LobbyController}.
     *
     * @param messageBean the message to be sent to all players in the lobby
     * @throws IOException if an I/O(socket error) occurs during message sending
     */
    private void sendToAll(MessageBean messageBean) throws IOException {
        for (String player : players) {
            messageBean.setReceiver(player);

            //Means that the prompt of the message should be red by the client even if the "promptReceiver" of the message
            //doesn't correspond to the nickname memorized in the client (the nickname that the player chosen)
            //See LocalModelUpdater and MessageBean classes.
            messageBean.setPromptForAll(true);

            lobbyController.sendLobbyUpdate(messageBean);
        }

    }

    /**
     * Sends the message only to the player that is set as the receiver of this message using {@link MessageBean#setReceiver(String)}
     * method.
     *
     * @param messageBean the message to forward to the player
     * @throws IOException if the message has not been sent using socket network technology.
     */
    private void sendToSingle(MessageBean messageBean) throws IOException {
        lobbyController.sendLobbyUpdate(messageBean);
    }

    /**
     * Starts the game by performing the necessary operations to transition lobby's players
     * into the game state. This includes removing the lobby from the list of active
     * lobbies and initializing the game with the players and game type.
     * The method assumes that the maximum number of players required for the game
     * has been reached and the lobby is no longer accepting new players. The method
     * interacts with the lobby controller to:
     * - Remove the lobby from the active lobby list.
     * - Initiate the game using the current player list and game type.
     */
    private void startGame() throws JsonProcessingException {
        logger.debug("Starting game " + gameType + " with " + players.size() + " players");

        lobbyController.startGame(players, gameType);
        lobbyController.removeLobby(this);


    }

    /**
     * Removes a player from the lobby's internal data structures and notifies the lobby controller to remove
     * all player nickname occurrences from the server.
     *
     * @param player The nickname of the player to remove.
     */
    private void removePlayer(String player) throws JsonProcessingException {
        stateMap.remove(player);
        players.remove(player);
        lobbyController.removePlayerOccurences(player);
    }

    /**
     * Sends an error message to a single player using the provided message details.
     * Updates the {@link MessageBean} with the error message and sets the status
     * code to {@code StatusCode.BAD_REQUEST}.
     *
     * @param message     the error message to be sent
     * @param messageBean the {@link MessageBean} object to be updated and sent
     */
    private void sendErrorMessage(String message, MessageBean messageBean) {
        messageBean.setPrompt(message);
        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
        try {
            sendToAll(messageBean);
        } catch (IOException e) {
            logger.error("Error sending error message to all players", e);
        }
    }

    /**
     * Registers an event with a given text and adds it to the provided message bean.
     *
     * @param text        the description of the event being registered
     * @param messageBean the message bean to which the event will be added
     */
    private void registerEvent(String text, MessageBean messageBean) {
        Event event = new Event(null, text);
        messageBean.addEvent(event);
    }

    /**
     * Registers an event with the specified text and player nickname and adds it to the provided message bean.
     *
     * @param text        the description of the event being registered
     * @param messageBean the message bean to which the event will be added
     * @param player      the nickname of the player associated with the event
     */
    private void registerEvent(String text, MessageBean messageBean, String player) {
        Event event = new Event(player, text);
        messageBean.addEvent(event);
    }
}