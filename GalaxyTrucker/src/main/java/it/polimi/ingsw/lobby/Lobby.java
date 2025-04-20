package it.polimi.ingsw.lobby;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.EmptyLobbyException;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Represents a singular Lobby of maximum 4 players. It is created by a player, which is the first to join it.
 * When all players are ready to start the game, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 */
public class Lobby {
    private int numOfCurrentPlayers;
    private int numOfMaxPlayers;
    private LinkedList<String> players;

    //Mappa con i nickname (String) dei player e le loro corrispettive fsm ()
    private HashMap<String, lobbyFiniteMachine> machines;

    /**
     * Class constructor.
     * It is called when a player wants to create and connect to a new Lobby.
     * @param playerNickName the nickname of the player that created this Lobby
     */
    public Lobby(String playerNickName) {
        players = new LinkedList<>();
        join(playerNickName);
    }

    /**
     * Allows for a player to join this Lobby.
     * @param playerNickName the nickname of the player joining this Lobby
     * @throws AlreadyPresentException if the player is already in this Lobby
     * @throws CollectionSizeLimitExceeded if this Lobby is already full
     */
    public void join(String playerNickName) throws AlreadyPresentException, CollectionSizeLimitExceeded {
        if(numOfCurrentPlayers < numOfMaxPlayers) {
            if(!players.contains(playerNickName)) {
                players.put(playerNickName, false);
                numOfCurrentPlayers++;
            } else {
                throw new AlreadyPresentException("Player already joined"); //messaggio "di debug"
            }
        } else {
            throw new CollectionSizeLimitExceeded("This Lobby is full"); //messaggio da mostrare all'utente
        }

    }

    /**
     * Disconnects a specific player from this Lobby.
     * @param playerNickName the name of the player to be disconnected
     * @throws NoSuchElementException if the player to be disconnected is not found in this Lobby
     */
    public void Leave(String playerNickName) throws NoSuchElementException {
        Boolean playerRemoved = players.remove(playerNickName);

        if(playerRemoved != null) {
            numOfCurrentPlayers--;
        } else {
            throw new NoSuchElementException("The player was not in this lobby"); //messaggio "di debug"
        }

        if(numOfCurrentPlayers == 0) {
            throw new EmptyLobbyException("The lobby is now empty. It should be destroyed soon"); //messaggio "di debug"
        }
    }

    /**
     * getter of NumOfCurrentPlayers.
     * @return the number of players currently in this Lobby
     */
    public int getNumOfCurrentPlayers() {
        return numOfCurrentPlayers;
    }

    /**
     * getter of the map of players in this Lobby.
     * @return the HashMap of Players in this Lobby
     */
    public HashMap<String, Boolean> getPlayers() {
        return players;
    }

    /**
     * Calculates the number of players that are ready in this Lobby.
     */
    private int calculateReadyPlayers() {
        int numOfReadyPlayers = 0;

        for (Boolean isReady : players.values()) {
            if(isReady) {
                numOfReadyPlayers++;
            }
        }

        return numOfReadyPlayers;
    }

    /**
     * Gives info on what is the current status of the Lobby.
     * It is shown in terms of number of players ready on the number of players in the Lobby
     * @return a String containing the info on the current status
     */
    public String showStatus() {
        int numOfReadyPlayers = calculateReadyPlayers();
        return numOfReadyPlayers + "/" + numOfCurrentPlayers + " players are ready";
    }
    //non credo sia il modo giusto di restituire un prompt al player. Probabilmente dovrei costruire un Message?
    //forse ha senso avere questo metodo che crea questa String, e LobbyController, che ha invocato questo metodo,
    //che crea il Message inserendo questa String come Prompt
}