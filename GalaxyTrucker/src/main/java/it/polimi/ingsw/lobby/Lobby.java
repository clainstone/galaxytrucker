package it.polimi.ingsw.lobby;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.utils.Parser;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a singular Lobby. It is created by a player, which is the first to join it. He also decides the number of players for this Lobby (between 2 and 4).
 * When there is the right number of players in this Lobby, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 *
 * @author Daniele Panza
 */
public class Lobby {
    private final LobbyController lobbyController;
    private final HashMap<String, PlayerStateName> stateMap = new HashMap<>();
    private final ArrayList<String> players = new ArrayList<>();
    private Integer maxPlayers;
    private Boolean gameType;
    private boolean isOpen = false;
    private boolean gameCreation = false;
    public static Logger logger = LogManager.getLogger(Lobby.class);

    /**
     * Creates a new lobby for the player who initiated it, setting him in the state
     * where he needs to choose the number of players, and if he desires to start(eventually) a trial game.
     *
     * @param lobbyController controller managing lobbies
     * @param inputCommand    command containing the information about the player creating the lobby
     */
    public Lobby(LobbyController lobbyController, InputCommand inputCommand) throws JsonProcessingException {
        this.lobbyController = lobbyController;
        setPlayerNickName(inputCommand);
        MessageBean messageBean = new MessageBean(inputCommand.getSender());
        messageBean = createCommandRegistry(messageBean);
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NUM_OF_PLAYERS);
        send(messageBean);
    }


    private MessageBean createCommandRegistry(MessageBean messageBean) {
        CommandRegistry commandRegistry = new CommandRegistry();

        //Creates the corresponding command
        CommandDefinition commandDefinition = new CommandDefinition(CommandName.CH,
                "<num_of_players(2-4), <trial_game>(true|false)>",
                "choose number of players and type of the game");

        //Adds the command to his registry
        commandRegistry.addCommand(commandDefinition);

        //Adds the registry to the message bean
        messageBean.setCommandRegistry(commandRegistry);
        return messageBean;
    }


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

    /**
     * Registers a player to the lobby by processing the provided input command.
     * The player is placed in a "WAIT" state until all players have joined.
     * When the maximum number of players is reached, the game starts and the lobby is closed for new registrations.
     *
     * @param inputCommand the input command containing information such as the sender's details
     */
    public void registerPlayer(InputCommand inputCommand) throws JsonProcessingException {
        stateMap.put(inputCommand.getSender(), PlayerStateName.WAIT);
        players.add(inputCommand.getSender());
        logger.debug("Registering non host player " + inputCommand.getSender());
        MessageBean messageBean = new MessageBean(inputCommand.getSender());
        messageBean.setPlayerStateName(PlayerStateName.WAIT);
        messageBean.setPrompt("Waiting for other players to join");
        send(messageBean);

        if (players.size() == maxPlayers) {
            gameCreation = true;
            isOpen = false;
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
    public void chooseNumOfPlayers(InputCommand inputCommand) throws JsonProcessingException {
        if (maxPlayers == null) {
            MessageBean messageBean = new MessageBean(inputCommand.getSender());
            try {

                //0
                int num = Integer.parseInt(inputCommand.getAttributesList().get(0));

                //1
                gameType = Parser.parseToBoolean(inputCommand.getAttributesList().get(1));


                if (num > 4 || num < 2) {
                    messageBean.setPrompt("Please enter a number between 2 and 4");
                    send(messageBean);
                    return;
                }
                maxPlayers = num;
                isOpen = true;
                stateMap.put(inputCommand.getSender(), PlayerStateName.WAIT);
                messageBean.setPlayerStateName(PlayerStateName.WAIT);
                messageBean.setPrompt("Waiting for other players to join");
                send(messageBean);
            } catch (NumberFormatException | IndexOutOfBoundsException | JsonProcessingException e) {
                messageBean.setPrompt("Please enter a number between 2 and 4");
                send(messageBean);
                return;
            } catch (IllegalArgumentException e) {
                messageBean.setPrompt("Please enter a valid field");
                send(messageBean);
            }
        } else {
            MessageBean messageBean = new MessageBean(inputCommand.getSender());
            messageBean.setPrompt("You already decided to choose num of players");
            send(messageBean);
        }
    }

    public void send(MessageBean messageBean) throws JsonProcessingException {
        for (String player : players) {
            messageBean.setReceiver(player);
            lobbyController.sendLobbyUpdate(messageBean);
        }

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
     * Handles the disconnection of all players from the lobby.
     *
     * @param inputCommand The command that triggered the disconnection, potentially containing relevant data (though not explicitly used in this snippet).
     */
    public void disconnect(InputCommand inputCommand) throws JsonProcessingException {

        ArrayList<String> playersSnapshot = new ArrayList<>(players);
        for (String player : playersSnapshot) {

            // Send a notification to the current player to initiate their disconnection sequence.
            MessageBean messageBean = new MessageBean(player);
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY);
            send(messageBean);
        }

        //Poisons all players in the lobby. Every update with the send method is forwarded to all players in that lobby
        MessageBean messageBean = new MessageBean();
        messageBean.setPoison(true);
        send(messageBean);

        // Iterate through a copy of players list to safely remove players.
        for (String player :playersSnapshot) {
            removePlayer(player);
        }

        // Instruct the lobby controller to remove this lobby
        lobbyController.removeLobby(this);
    }


    /**
     * Removes a player from the lobby's internal data structures and notifies the lobby controller.
     * @param player The nickname of the player to remove.
     */
    private void removePlayer(String player) throws JsonProcessingException {
        stateMap.remove(player);
        players.remove(player);
        lobbyController.removePlayerOccurences(player);
    }


    public ArrayList<String> getPlayers() {
        return new ArrayList<>(stateMap.keySet());
    }

    /**
     * Determines if the lobby is in the setup phase.
     * The lobby is considered to be setting up if there is exactly one player
     * and that player is in the state of choosing the number of players.
     *
     * @return {@code true} if the lobby has one player and the player's state is
     * {@code CHOOSE_NUM_OF_PLAYERS}, otherwise {@code false}.
     */
    public boolean isLobbySettingUp() {
        if (players.size() == 1 && stateMap.get(players.getFirst()).equals(PlayerStateName.CHOOSE_NUM_OF_PLAYERS)) {
            return true;
        } else return false;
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
}