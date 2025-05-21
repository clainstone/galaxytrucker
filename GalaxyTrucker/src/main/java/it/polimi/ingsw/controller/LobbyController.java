package it.polimi.ingsw.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Controller that manages the logic behind the Lobbies.
 *
 * @author Daniele Panza
 */
public class LobbyController implements Controller {
    private static Logger logger = LogManager.getLogger(LobbyController.class);
    private Server server;
    private CopyOnWriteArrayList<Lobby> lobbies;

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
     * Disconnects all players in that lobby.
     * @param command the input command containing the player information to disconnect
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
                if(chosenLobby.isGameBeingCreated()) {

                    //if the previous player started the game, so the message needs to be redirected to the game controller.
                    server.executeRMICommand(command);
                }
                else chosenLobby.disconnect(command);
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
            return;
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
            createNewLobby(this, command);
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
     * Starts a new game session using the specified players and game type.
     * Delegates the game initialization to the server.
     *
     * @param players  the list of player names who will participate in the game
     * @param gameType the type of game; {@code true} for level two game, {@code false} for trial
     */
    public void startGame(ArrayList<String> players, Boolean gameType) {
        server.startGame(players, gameType);
    }

    /**
     * Removes all occurrences of the specified player from the system.
     * Delegates the removal operation to the server.
     *
     * @param player the name of the player whose occurrences are to be removed
     */
    public void removePlayerOccurences(String player) {
        server.removePlayerOccurences(player);
    }


    private void createNewLobby(LobbyController lobbyController, InputCommand command) throws JsonProcessingException {
        Lobby newLobby = new Lobby(lobbyController, command);
        lobbies.add(newLobby);
    }

    private void sendCommandToGameController(InputCommand command) {

    }


}
