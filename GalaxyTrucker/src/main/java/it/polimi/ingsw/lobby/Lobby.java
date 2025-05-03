package it.polimi.ingsw.lobby;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.utils.Parser;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Represents a singular Lobby. It is created by a player, which is the first to join it. He also decides the number of players for this Lobby (between 2 and 4).
 * When there is the right number of players in this Lobby, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 * @author Daniele Panza
 */
public class Lobby {
    private final LobbyController lobbyController;
    private final HashMap<String, LobbyPlayerState> stateMap = new HashMap<>();
    private final ArrayList<String> players = new ArrayList<>();
    private int maxPlayers;
    private Boolean gameType;
    private boolean isOpen = false;

    /**
     * Creates a new lobby for the player who initiated it, setting them in the state
     * where they need to choose the number of players.
     * @param lobbyController controller managing lobbies
     * @param inputCommand    command containing the information about the player creating the lobby
     */
    public Lobby(LobbyController lobbyController, InputCommand inputCommand) {
        this.lobbyController = lobbyController;
        String playerNick = inputCommand.getSender();

        // Set the initial state for the player
        stateMap.put(playerNick, LobbyPlayerState.CHOOSING_NUM_OF_PLAYERS);

        // Prompt the player to make their choice
        sendNumPlayersPrompt(playerNick);
    }

    /**
     * Sends a prompt to the player to choose the number of players and game type.
     * @param playerNick the nickname of the player to send the prompt to
     */
    private void sendNumPlayersPrompt(String playerNick) {
      //  MessageBean messageBean = new MessageBean(playerNick);
     //   messageBean.addCommand("CHOOSE_NUM");
     //   messageBean.setLobbyPlayerState("CHOOSING_NUM_OF_PLAYERS");
     //   messageBean.setPrompt("Choose the number of players, and the type of the game");
     //   send(messageBean);
    }

    /**
     * Checks if the lobby has reached its maximum capacity of players.
     * @return {@code true} if the number of players in the lobby is equivalent to the maximum allowed players,
     * otherwise {@code false}.
     */
    public boolean isFull() {
        return stateMap.size() == maxPlayers;
    }

    /**
     * Checks if the lobby is open to registrations.
     * @return {@code true} if the lobby is open, otherwise {@code false}
     */
    public boolean isOpen() {
        return isOpen;
    }

    /**
     * Registers a player to the lobby by processing the provided input command.
     * The player is placed in a "WAIT" state until all players have joined.
     * When the maximum number of players is reached, the game starts and the lobby is closed for new registrations.
     * @param inputCommand the input command containing information such as the sender's details
     */
    public void registerPlayer(InputCommand inputCommand) {
      //  MessageBean messageBean = new MessageBean(inputCommand.getSender());
       // messageBean.setLobbyPlayerState("WAIT"); //UNA VOLTA MESSO NELLO STATO DI WAIT GLI VENGONO TOLTI TUTTI I COMANDI(DA SCRIVERE NELLO STATO CONCRETO DEL LIGHTPLAYERSTATE), normalmente nel controller tale rimozione comandi é fatta lato server, qui sarebbe scomodo
     //   messageBean.setPrompt("Wait until all players have joined");
      //  send(messageBean);
      //  stateMap.put(inputCommand.getSender(), LobbyPlayerState.WAIT);
      //  players.add(inputCommand.getSender());
      //  if (stateMap.size() == maxPlayers) {
      //      isOpen = false;
      //      startGame();
      //  }
    }

    /**
     * Handles the selection of the number of players for the lobby. Validates the number
     * provided, ensures it is between the acceptable range, and updates the lobby state
     * accordingly. If the input is valid, the lobby is opened for player registration.
     * If the input is invalid, an appropriate prompt message is sent to the sender.
     * @param inputCommand the input command containing the sender's details and the input data,
     *                     which is expected to be a number representing the desired number of players.
     */
    public void chooseNumOfPlayers(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(inputCommand.getSender());
        try {
            int num = Integer.parseInt(inputCommand.getAttributesMap().get("numOfPlayers"));
            gameType = Parser.parseToBoolean(inputCommand.getAttributesMap().get("isTrial"));
            if (num > 4 || num < 2) {
                messageBean.setPrompt("Please enter a number between 2 and 4");
                send(messageBean);
                return;
            }
            maxPlayers = num;
         //   messageBean.setLobbyPlayerState("WAIT");
            messageBean.setPrompt("Wait until all players have joined");
            isOpen = true;
            send(messageBean);
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Please enter a number between 2 and 4");
            send(messageBean);
            return;
        } catch (IllegalArgumentException e) {
            messageBean.setPrompt("Please enter a valid field");
            send(messageBean);
        }
    }

    public void send(MessageBean messageBean) {
        lobbyController.sendLobbyUpdate(messageBean);
    }

    /**
     * Starts the game by performing the necessary operations to transition the lobby
     * into the game state. This includes removing the lobby from the list of active
     * lobbies and initializing the game with the players and game type.
     * The method assumes that the maximum number of players required for the game
     * has been reached and the lobby is no longer accepting new players. The method
     * interacts with the lobby controller to:
     * - Remove the lobby from the active lobby list.
     * - Initiate the game using the current player list and game type.
     */
    private void startGame() {
        lobbyController.removeLobby(this);
        lobbyController.startGame(players, gameType);
    }

    /**
     * Disconnects a player from the lobby based on the provided input command.
     * If the lobby has only one player, it removes the entire lobby and all player occurrences associated with the sender.
     * Otherwise, it removes the player's state and occurrence from the lobby.
     * @param inputCommand the input command containing information about the sender who is disconnecting
     */
    public void disconnect(InputCommand inputCommand) {
        String player = inputCommand.getSender();
        removePlayer(player);
        if (players.isEmpty()) {
            lobbyController.removeLobby(this);
        }
    }

    /**
     * Removes a player from the lobby and notifies the lobby controller.
     * @param player the player to remove
     */
    private void removePlayer(String player) {
        stateMap.remove(player);
        players.remove(player);
        lobbyController.removePlayerOccurences(player);
    }


    public ArrayList<String> getPlayers() {
        return new ArrayList<>(stateMap.keySet());
    }

}