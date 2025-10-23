package it.polimi.ingsw.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Controller that manages the logic behind the Lobbies.
 * This class is responsible for handling incoming commands related to lobby management,
 * such as connecting players, choosing the number of players for a game,
 * and disconnecting players. It orchestrates the creation and removal of lobbies
 * and delegates specific lobby-related operations to individual {@link Lobby} instances.
 * It also interacts with the {@link Server} to send updates and initiate game sessions.
 *
 * @author Daniele Panza, Alessandro Palliccia
 */
public class LobbyController implements Controller {
    private static final Logger logger = LogManager.getLogger(LobbyController.class);
    private final Server server;
    private final CopyOnWriteArrayList<Lobby> lobbies;

/*================================CONSTRUCTORS AREA==================================*/
    public LobbyController(Server server) {
        this.server = server;
        lobbies = new CopyOnWriteArrayList<>();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Sends a lobby update to the server with the provided message.
     *
     * @param messageBean the message containing the details of the lobby update to be sent
     */
    public void sendLobbyUpdate(MessageBean messageBean) throws IOException {
        String receiver = messageBean.getReceiver();
        server.sendToSinglePlayer(receiver, messageBean);
    }

    /**
     * Removes the specified lobby from the list of active lobbies.
     *
     * @param lobby the lobby to be removed
     */
    public void removeLobby(Lobby lobby) {
        lobbies.remove(lobby);
    }

    /**
     * Starts the game by performing the necessary operations to transition lobby's players
     * into the game state.
     * The method : interacts with the Server controller to initiate the game using the current player list and game type.
     */
    public void startGame(ArrayList<String> players, Boolean gameType) throws JsonProcessingException {
        server.startGame(players, gameType);
    }

    /**
     * Removes all occurrences of the specified player from the Server.
     * Delegates the removal operation to the server.
     *
     * @param player the name of the player whose occurrences are to be removed
     */
    public void removePlayerOccurences(String player) {
        server.removePlayerOccurences(player);
    }

    /**
     * Disconnects a player from their current lobby.
     * If the player is found in an active lobby (either open, setting up),
     * the method attempts to disconnect them. If the game is already being created,
     * the disconnection command is redirected to the game controller. Otherwise,
     * the disconnection is handled by the lobby itself.
     *
     * @param command the input command containing the player information
     * @throws JsonProcessingException
     */
    private void disconnect(InputCommand command) throws IOException {
        String player = command.getSender();

        // Iterate through all lobbies to find the one the player is in.
        // Each lobby is synchronized individually to prevent concurrent modifications
        // while checking its state and performing actions.
        for (Lobby lobby : lobbies) {
            synchronized (lobby) {

                // Check if the lobby is in a state where a player might be present
                // (open, setting up, or game being created).
                if (lobby.isOpen() && !lobby.isFull() || lobby.isLobbySettingUp() || lobby.isGameBeingCreated()) {

                    // If the current lobby contains the player, proceed with disconnection logic.
                    if (lobby.getPlayers().contains(player)) {

                        // If the game is currently being created within this lobby,
                        // redirect the disconnection command to the game controller.
                        // This handles a rare case where a player disconnects during game setup,
                        // as the lobby might be removed from active lobbies shortly after game creation.
                        if (lobby.isGameBeingCreated()) {

                            //Wait 500ms.
                            try {
                                Thread.sleep(500);
                            } catch (InterruptedException e) {
                                throw new RuntimeException();
                            }
                            server.executeCommand(command);
                        } else {
                            // Otherwise, delegate the disconnection directly to the lobby itself.
                            lobby.disconnect(command);
                        }
                        return;
                    }
                }
            }
        }
    }

    /**
     * Handles the process of selecting the number of players for a lobby(also selecting the type of the game).
     * Delegates the operation to the appropriate lobby based on the player specified in the command.
     *
     * @param command the input command containing the player's information
     */
    private void chooseNumOfPlayers(InputCommand command) throws IOException {
        String player = command.getSender();
        for (Lobby lobby : lobbies) {
            synchronized (lobby) {
                // Checks if the lobby is in setup phase.
                if (lobby.isLobbySettingUp()) {
                    // Verifies if the player is in this lobby.
                    if (lobby.getPlayers().contains(player)) {
                        lobby.chooseNumOfPlayers(command);
                        return;
                    }
                }
            }
        }
    }

    /**
     * Adds a player to an existing lobby or creates a new lobby if the player is not already in one.
     *
     * @param command the input command containing the player's details and command type
     */
    private void addPlayerToLobbyOrCreateANewOne(InputCommand command) throws IOException {
        for (Lobby lobby : lobbies) {
            synchronized (lobby) {
                if (lobby.isOpen() && !lobby.isFull()) {
                    lobby.registerPlayer(command);
                    return;
                }
            }
        }
        logger.debug(command.getSender() + " is creating a new lobby");
        createNewLobby(command);
    }

    /**
     * Creates a new lobby and adds it to the list of active lobbies.
     *
     * @param command the command to be passed to the lobby in order to be created
     * @throws JsonProcessingException
     */
    private void createNewLobby(InputCommand command) throws IOException {
        Lobby newLobby = new Lobby(this, command);
        lobbies.add(newLobby);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Handles the incoming messages and processes them based on the command type.
     *
     * @param message the incoming {@code InputCommand} containing the command to process
     */
    @Override
    public void acceptMessage(InputCommand message) throws IOException {
        CommandName command = message.getCommand();
        if (command.equals(CommandName.CONN)) {
            addPlayerToLobbyOrCreateANewOne(message);
            logger.debug("Player " + message.getSender() + " is joining a lobby");
        } else if (command.equals(CommandName.CHOOSE)) {
            chooseNumOfPlayers(message);
            logger.debug("Player " + message.getSender() + " is choosing number of players");
        } else if (command.equals(CommandName.DIS)) {
            disconnect(message);
            logger.debug("Player " + message.getSender() + " is disconnecting from a lobby");
        } else {

            //This command can't be executed in the lobby controller
            MessageBean messageBean = new MessageBean(message.getSender());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setMessageId(message.getMessageId());
            messageBean.setPrompt("Invalid command");
            messageBean.setReceiver(message.getSender());
            sendLobbyUpdate(messageBean);
        }
    }

}
