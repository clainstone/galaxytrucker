package it.polimi.ingsw.lobby;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.InvalidInputException;

import java.util.LinkedList;

/**
 * Represents a singular Lobby. It is created by a player, which is the first to join it. He also decides the number of players for this Lobby (between 2 and 4).
 * When there is the right number of players in this Lobby, this Lobby dies and the players go to the Game.
 * The management of the Lobby objects is done by the LobbyController.
 * @author Daniele Panza
 */
public class Lobby {
    private int numOfCurrentPlayers;
    private int numOfMaxPlayers;
    private LinkedList<String> players; //VA CAMBIATA IN ARRAYLIST PER RENDERLA UNIFORME NEL CODICE (IN MESSAGEBEAN E' ARRAYLIST, QUINDI IPOTIZZO SIA COSI' ANCHE DA ALTRE PARTI)

    //attributo che rappresenta se ci si può unire a questa lobby (open), oppure se non ci si può unire (perché piena, o perché il creatore non ha ancora deciso il numero di giocatori)
    private boolean open;

    /**
     * Class constructor.
     * It is called when a player wants to create and connect to a new Lobby.
     * @param playerNickName the nickname of the player that created this Lobby
     */
    public Lobby(String playerNickName) {
        players = new LinkedList<>();
        numOfCurrentPlayers = 0;
        numOfMaxPlayers = 2; //va dato un valore iniziale per poter fare il confronto dentro la join senza errori
        join(playerNickName);
        open = false;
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
                players.addFirst(playerNickName);
                numOfCurrentPlayers++;
                if(numOfCurrentPlayers == numOfMaxPlayers) {
                    open = false;
                }
            } else {
                throw new AlreadyPresentException("Player already joined"); //messaggio "di debug"
            }
        } else {
            throw new CollectionSizeLimitExceeded("This Lobby is already full"); //messaggio "di debug"
        }
    }
    //nota: io sincronizzo in LobbyController, in modo tale che un solo thread alla volta va a chiamare join().
    //non so se si possa (perché il lock è già preso da fuori appunto) sincronizzare anche qua dentro. Non so neanche se
    //abbia senso sinceramente.

    /**
     * Sets the number of players for this match.
     * @param numOfMaxPlayers the number of players for this match (must be between 2 and 4)
     * @throws InvalidInputException if the number of players chosen is not between 2 and 4
     */
    public void setNumOfMaxPlayers(int numOfMaxPlayers) throws InvalidInputException {
        if(numOfMaxPlayers >= 2 && numOfMaxPlayers <= 4) {
            this.numOfMaxPlayers = numOfMaxPlayers;
            open = true;
        } else {
            throw new InvalidInputException("Maximum number of player for this match must be between 2 and 4"); //messaggio per il giocatore
        }
    }
    //nota differente: credo vada reso impossibile a chiunque unirsi alla lobby fino a che il creatore della lobby non
    //decide il numero di giocatori per questa partita.

    /**
     * Gives info on what is the current status of the Lobby.
     * It is shown in terms of number of players on the number of maximum players in this Lobby, combined with the names of the players.
     * @return a String containing the info on the current status
     */
    public String showStatus() {
        StringBuilder status = new StringBuilder(numOfCurrentPlayers + "/" + numOfMaxPlayers + " players are in this lobby. The names of the players are:");
        int counter = 1;
        for (String pl : players) {
            status.append(" " + counter + ": " + pl);
            counter++;
        }

        return status.toString();
    }
    //nota: io sincronizzo in LobbyController, in modo tale che non ci possa essere un altro thread che esegue join() mentre
    //sto calcolando i giocatori presenti nella lobby.
    //non so se si possa (perché il lock è già preso da fuori appunto) sincronizzare anche qua dentro. Non so neanche se
    //abbia senso sinceramente.

    /**
     * Gives info on whether this Lobby is full or not.
     * @return the answer to the question "Is this lobby full?" as a boolean
     */
    public boolean isFull() {
        if(numOfCurrentPlayers == numOfMaxPlayers) {
            return true;
        } else {
            return false;
        }
    }
    //nota: io sincronizzo in LobbyController, in modo tale che non ci possa essere un altro thread che esegue join() mentre
    //sto calcolando i giocatori presenti nella lobby.
    //non so se si possa (perché il lock è già preso da fuori appunto) sincronizzare anche qua dentro. Non so neanche se
    //abbia senso sinceramente.

    /**
     * Gives info on whether this Lobby is open or not.
     * @return the answer to the question "Is this lobby open?" as a boolean
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Gives access to the LinkedList of nickname of players in this Lobby.
     * @return a reference to the LinkedList of nicknames of players present in this Lobby.
     */
    public LinkedList<String> getPlayers() {
        return players;
    }
}