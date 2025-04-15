package it.polimi.ingsw.lobby;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.model.player.Player;

import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Represents a singular Lobby of maximum 4 players. It is created by a player, which is the first to join it.
 * When all players are ready to start the game, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 */
public class Lobby {
    private int numOfCurrentPlayers;
    private LinkedList<Player> players;
    //forse non va bene Player perché non esiste ancora come classe. Più probabile sia semplicemente una stringa come
    //nickname.
    //forse si può fare come mappa HashMap<String, Boolean> dove il booleano rappresenta l'essere pronti per iniziare la
    //partita

    /**
     * Class constructor.
     * It is called when a player wants to create and connect to a new Lobby.
     * @param player the player that created this Lobby
     */
    public Lobby(Player player) {
        players = new LinkedList<Player>();
        join(player);
    }

    /**
     * Empty Class Constructor for Jackson.
     */
    public Lobby() {}

    /**
     * Allows for a player to join this Lobby.
     * @param player the player joining this Lobby
     * @throws AlreadyPresentException if the player is already in this Lobby
     * @throws CollectionSizeLimitExceeded if there are already 4 players connected to this Lobby
     */
    public void join(Player player) throws AlreadyPresentException, CollectionSizeLimitExceeded {
        int numMaxPlayers = 4;

        if(numOfCurrentPlayers >= numMaxPlayers) {
            throw new CollectionSizeLimitExceeded("This Lobby is full"); //messaggio da mostrare all'utente
        }

        if(!players.contains(player)) {
            players.addFirst(player);
            numOfCurrentPlayers++;
        } else {
            throw new AlreadyPresentException("Player already joined"); //messaggio "di debug"
        }
    }
    //bisogna anche controllare che non ci sia già un giocatore col tuo stesso nickname, perché in tal caso va modificato
    //(dentro la stessa lobby stiamo parlando)

    /**
     * Disconnects a specific player from this Lobby.
     * @param player the player to be disconnected
     * @throws NoSuchElementException if the player to be disconnected is not found in this Lobby
     */
    public void Leave(Player player) throws NoSuchElementException {
        boolean playerRemoved = players.remove(player);

        if(playerRemoved) {
            numOfCurrentPlayers--;
        } else {
            throw new NoSuchElementException("The player was not in this lobby");
        }
    }
    //va lanciata una qualche eccezione nel caso la lista dei giocatori rimanga vuota, così si può eliminare (rimuovere)
    //la Lobby dal LobbyController

    /**
     * getter of NumOfCurrentPlayers.
     * @return the number of players currently in this Lobby
     */
    public int getNumOfCurrentPlayers() {
        return numOfCurrentPlayers;
    }

    /**
     * getter of the list of players in this Lobby.
     * @return the List of Players in this Lobby
     */
    public LinkedList<Player> getPlayers() {
        return players;
    }

    //getStato? il giocatore dovrebbe poter chiedere quanti giocatori ci sono (e sono pronti) nella propria Lobby
}