package it.polimi.ingsw.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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

    public LobbyController(Server server) {
        this.server = server;
        lobbies = new CopyOnWriteArrayList<>();
    }

    /**
     * Handles the incoming messages and processes them based on the command type.
     *
     * @param message the incoming {@code InputCommand} containing the command to process
     */
    @Override
    public void acceptMessage(InputCommand message) throws JsonProcessingException {
        CommandName command = message.getCommand();
        if (command.equals(CommandName.CONN)) {
            addPlayerToLobbyOrCreateANewOne(message);
            logger.debug("Player " + message.getSender() + " is joining a lobby");
        } else if (command.equals(CommandName.CH)) {
            chooseNumOfPlayers(message);
            logger.debug("Player " + message.getSender() + " is choosing number of players");
        } else if (command.equals(CommandName.DIS)) {
            disconnect(message);
            logger.debug("Player " + message.getSender() + " is disconnecting from a lobby");
        } else {
            logger.error("Client sends an invalid command,that command should be checked in the client");
        }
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
    private void disconnect(InputCommand command) throws JsonProcessingException {
        String player = command.getSender();
        Lobby chosenLobby = null;
        synchronized (lobbies) {
            for (Lobby lobby : lobbies) {
                if (lobby.isOpen() && !lobby.isFull() || lobby.isLobbySettingUp() || lobby.isGameBeingCreated()) {
                    if (lobby.getPlayers().contains(player)) {
                        chosenLobby = lobby;
                        break;
                    }
                }
            }
        }
        if (chosenLobby != null) {

            synchronized (chosenLobby) {
                /*
                This is very rare but can happen when a player tries to disconnect from a lobby during the phase
                of the creation of the game. In this case, the disconnection command is redirected to the game controller.
                That's necessary because the lobby is removed from the list of active lobbies right after the end of the
                creation of the game
                 */
                if (chosenLobby.isGameBeingCreated()) {
                    server.executeRMICommand(command);
                } else chosenLobby.disconnect(command);
            }
            return;
        }
        logger.debug("Player" + command.getSender() + "asked to disconnect right after that another player did it");
    }

    /**
     * Handles the process of selecting the number of players for a lobby(also selecting the type of the game).
     * Delegates the operation to the appropriate lobby based on the player specified in the command.
     *
     * @param command the input command containing the player's information
     */
    private void chooseNumOfPlayers(InputCommand command) throws JsonProcessingException {
        String player = command.getSender();
        Lobby chosenLobby = null;
        synchronized (lobbies) {
            for (Lobby lobby : lobbies) {
                if (lobby.isOpen() && !lobby.isFull() || lobby.isLobbySettingUp()) {
                    if (lobby.getPlayers().contains(player)) {
                        chosenLobby = lobby;
                    }
                }
            }
        }
        if (chosenLobby != null) {
            synchronized (chosenLobby) {
                chosenLobby.chooseNumOfPlayers(command);
            }
        }
    }

    /**
     * Adds a player to an existing lobby or creates a new lobby if the player is not already in one.
     *
     * @param command the input command containing the player's details and command type
     */
    private void addPlayerToLobbyOrCreateANewOne(InputCommand command) throws JsonProcessingException {
        String player = command.getSender();
        Lobby chosenLobby = null;
        synchronized (lobbies) {
            for (Lobby lobby : lobbies) {
                if (lobby.isOpen() && !lobby.isFull()) {
                    chosenLobby = lobby;
                }
            }
        }
        if (chosenLobby != null) {
            synchronized (chosenLobby) {
                chosenLobby.registerPlayer(command);
            }
        } else {
            createNewLobby(command);
            logger.debug(command.getSender() + "is creating a new lobby");
        }
    }

    /**
     * Sends a lobby update to the server with the provided message.
     *
     * @param messageBean the message containing the details of the lobby update to be sent
     */
    public void sendLobbyUpdate(MessageBean messageBean) throws JsonProcessingException {
        server.sendLobbyUpdate(messageBean);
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
    public void startGame(ArrayList<String> players, Boolean gameType) {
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
     * Creates a new lobby and adds it to the list of active lobbies.
     *
     * @param command the command to be passed to the lobby in order to be created
     * @throws JsonProcessingException
     */
    private void createNewLobby(InputCommand command) throws JsonProcessingException {
        Lobby newLobby = new Lobby(this, command);
        lobbies.add(newLobby);
    }

}
