package it.polimi.ingsw.model.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.card.Visitor;
import it.polimi.ingsw.model.board.FlightBoard;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.utils.Parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@JsonIgnoreProperties(value = {"outboundQueue", "visitor", "gameState", "playerinTurn"})
public class Game {
    private GameState gameState;
    private int numOfCurrentPlayers;
    private Player playerinTurn;
    private FlightBoard flightBoard;
    private ArrayList<Player> playerList;
    private ArrayList<String> playerNickList;
    private LinkedBlockingQueue<Message> outboundQueue = new LinkedBlockingQueue<>();
    private int numOfPlayers;
    private Boolean isTrial;
    private Visitor visitor;
    private GameContextBean gameContextBean;

    public Game(InputMessage startMessage, LinkedBlockingQueue<Message> outboundQueue) {
        this.outboundQueue = outboundQueue;
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        //ora è necessario creare ogni giocatore in base alla lista dei nomi dei giocatori
        //quando tale costruttore termina notifica ai giocatori la creazione del gioco, il controller mette in ascolto l'inbound queue
        createPlayers();
        randomlySetSuperUser();
        //ora è necessario costruire la FlightBoard
        flightBoard = new FlightBoard(isTrial, this); //crea anche tutte le carte
        //Visitor got reference to this game, is crucial to change states
        visitor = new Visitor(this);
        acceptMessageForAll(startMessage); //necessario acceptMessageForAll
        gameContextBean = new GameContextBean();
    }

    public Game() {
    }


    public void setNumOfCurrentPlayers(int numOfCurrentPlayers) {
        this.numOfCurrentPlayers = numOfCurrentPlayers;
    }


    public Player getPlayerInTurn() {
        return playerinTurn;
    }

    public FlightBoard getFlightBoard() {
        return flightBoard;
    }

    public ArrayList<Player> getPlayerList() {
        return playerList;
    }

    public void setPlayerList(ArrayList<Player> playerList) {
        if (!playerList.isEmpty()) {
            this.playerList = new ArrayList<>(playerList);
        }
    }

    public int getNumOfCurrentPlayers() {
        return numOfCurrentPlayers;
    }

    public void removePlayer(Player player) {
        for (Player player1 : playerList) {
            if (player1.equals(player)) {
                playerList.remove(player);
            }
        }
    }

    public void setPlayerinTurn(Player playerinTurn) {
        this.playerinTurn = playerinTurn;
    }

    public void setCurrentFlighBoard(FlightBoard flightBoard) {
        this.flightBoard = flightBoard;
    }

    public void addPlater(Player player) {
        playerList.add(player);
    }

    public void setGameState(GameState state) {
        this.gameState = state;
    }

    public GameState getGameState() {
        return gameState;
    }

    /**
     * Retrieves the player names from the given message and return the list of such names to the caller
     *
     * @param inputMessage the message from which retrieves name
     */
    private void getPlayerNames(InputMessage inputMessage) {
        playerNickList = new ArrayList<String>();
        HashMap<String, String> attributesMap;
        attributesMap = inputMessage.getAttributesMap();
        playerList = new ArrayList<>();
        if (attributesMap.containsKey("FirstPlayerNick")) {
            playerNickList.add(attributesMap.get("FirstPlayerNick"));
        }
        if (attributesMap.containsKey("SecondPlayerNick")) {
            playerNickList.add(attributesMap.get("SecondPlayerNick"));
        }
        if (attributesMap.containsKey("ThirdPlayerNick")) {
            playerNickList.add(attributesMap.get("ThirdPlayerNick"));
        }
        if (attributesMap.containsKey("FourthPlayerNick")) {
            playerNickList.add(attributesMap.get("FourthPlayerNick"));
        }
    }

    /**
     * Creates player objects used in this game.
     */
    private void createPlayers() {
        playerList = new ArrayList<>();
        Object commonLock = new Object();
        for (String playerNick : playerNickList) { //bisogna scegliere i colori dei razzi in seguito
            Player createdPlayer = new Player(playerNick, this, commonLock);
            playerList.add(createdPlayer);
        }
        numOfPlayers = playerList.size();
        numOfCurrentPlayers = numOfPlayers;
        if (numOfPlayers == 0) {
            throw new IllegalArgumentException("ERROR : This game can't start with zero players");
        }
    }

    /**
     * Sets a random super user in order to be fair with players, the first player don't need to be necessarily the
     * super user
     */
    private void randomlySetSuperUser() {
        Random rand = new Random();
        int randomNum = rand.nextInt(numOfPlayers);
        for (int i = 0; i < numOfCurrentPlayers; i++) {
            if (i == randomNum) {
                playerList.get(i).setIsSuperUser(true);
            } else {
                playerList.get(i).setIsSuperUser(false);
            }
        }

    }

    /**
     * Gets the visitor associated with this game
     *
     * @return the reference to the visito
     */
    public Visitor getVisitor() {
        return visitor;
    }


    /**
     * @return if this is a trial game
     */
    public boolean isTrial() {
        return isTrial;
    }

    /**
     * Send the message to the network module
     *
     * @param message the message to be sent
     */
    public void sendMessage(Message message) {
        synchronized (outboundQueue) {
            try {
                System.out.println("Tutto ha funzionato"); //debug
                outboundQueue.offer(message, 1, TimeUnit.DAYS);
            } catch (InterruptedException e) {
                System.out.println("ERRORE : sendMessage interruptedexception");
            }
        }

    }

    /**
     * Sends the message to the player who is the sender of this message
     *
     * @param message the messaged sent
     */
    public void acceptMessage(InputMessage message) {
        boolean found = false;
        String sender = message.getSender();
        for (Player player : playerList) {
            if (sender.equals(player.getNickname())) {
                found = true;
                player.acceptMessage(message);
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("ERROR : Player not found"); //non deve andare al player é di debug
        }

    }

    //non ci dovrebbero ancora essere conflitti di accesso in modifica

    /**
     * Sends the message to all players registered in this game
     *
     * @param message the message sent
     */
    public void acceptMessageForAll(InputMessage message) {
        for (Player player : playerList) {
            new Thread(() -> player.acceptMessage(message)).start();
        }
    }


    /**
     * Retrieves the map of player positions
     */
    public Map<String, Integer> getPlayerPositions() {
        Map<String, Integer> playerPositions = new HashMap<>();
        for (Player player : playerList) {
            playerPositions.put(player.getNickname(), player.getPlayerPos());
        }
        return playerPositions;
    }

    /**
     * Retrieves the current GameContextBean instance associated with this game.
     * The GameContextBean serves as a temporary cache initialized with null
     * values for transition purposes during game phases.
     *
     * @return the current GameContextBean instance
     */
    public GameContextBean getGameContextBean() {
        return gameContextBean;
    }


    /**
     * Sets the GameContextBean instance for the current game.
     * The GameContextBean serves as a temporary data cache that is typically re-initialized
     * with null values upon transitioning to a new card or game phase.
     *
     * @param gameContextBean the GameContextBean instance to be associated with the game
     */
    public void setGameContextBean(GameContextBean gameContextBean) {
        this.gameContextBean = gameContextBean;
    }

    public ArrayList<String> getPlayerNickList() {
        return playerNickList;
    }


    public HashMap<String, Command> getPlayerCommandMap(Player player) {
        PlayerFiniteStateMachine playerFiniteStateMachine = player.getFiniteStateMachine();
        PlayerState playerState = playerFiniteStateMachine.getCurrentState();
        return playerState.getCommandMap();
    }

}
