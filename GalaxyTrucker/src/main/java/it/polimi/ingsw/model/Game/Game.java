package it.polimi.ingsw.model.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.visitor.CardVisitor;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.Parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Phaser;
import java.util.concurrent.TimeUnit;

@JsonIgnoreProperties(value = {"outboundQueue", "visitor", "gameState", "playerinTurn"})
public class Game {
    private GameState gameState;
    private Player playerinTurn;
    private FlightBoard flightBoard;
    private ArrayList<Player> playerList; //current players
    private ArrayList<Player> startingPlayersList; //players joined to this game at the beginning
    private ArrayList<Player> defeatedPlayersList; //defeated players, they cannot send set commands anymore
    private ArrayList<String> playerNickList;
    private LinkedBlockingQueue<Message> outboundQueue = new LinkedBlockingQueue<>();
    private Boolean isTrial;
    private CardVisitor cardVisitor;
    private GameContextBean gameContextBean;
    private final int shipWidth = 7;
    private final int shipHeight = 5;
    private CyclicBarrier cyclicBarrier;
    private AttributeExtractorVisitor attributeExtractorVisitor;

    public Game(InputMessage startMessage, LinkedBlockingQueue<Message> outboundQueue) {
        this.outboundQueue = outboundQueue;
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        randomlySetSuperUser();
        Phaser phaser = new Phaser(0);
        createPlayers(phaser);
        flightBoard = new FlightBoard(isTrial, this);
        cardVisitor = new CardVisitor(this);
        //acceptMessageForAll(startMessage);
        gameContextBean = new GameContextBean();
        attributeExtractorVisitor = new AttributeExtractorVisitor(this);
    }

    public Game() {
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
    private void createPlayers(Phaser phaser) {
        playerList = new ArrayList<>();
        for (String playerNick : playerNickList) {
            new Thread(() -> {
                Player createdPlayer = new Player(playerNick, this, phaser);
                playerList.add(createdPlayer);
            }).start();

        }
        startingPlayersList = new ArrayList<>(playerList);
    }

    /**
     * Sets a random super user in order to be fair with players, the first player don't need to be necessarily the
     * super user
     */
    private void randomlySetSuperUser() {
        Random rand = new Random();
        int randomNum = rand.nextInt(playerNickList.size());
        for (int i = 0; i < playerList.size(); i++) {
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
    public CardVisitor getVisitor() {
        return cardVisitor;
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
        Player player = getPlayerByNickname(message.getSender());
        if (player.getLock().tryLock()) {
            player.acceptMessage(message);
            player.getLock().unlock();
        } else {
            MessageBean messageBean = new MessageBean(player);
            messageBean.setPrompt("Wait, try again later your command is being processed");
            try {
                messageBean.serialize();
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            sendMessage(new MessageWrapper(messageBean.getSerializedString()));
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
     * with null values upon transitioning to a new Card or game phase.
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

    /**
     * Gets the reference to the list of staring players registered to this game
     */
    public ArrayList<Player> getStartingPlayersList() {
        return startingPlayersList;
    }

    /**
     * Sets the list of defeated players
     */
    public void setDefeatedPlayersList(ArrayList<Player> defeatedPlayersList) {
        this.defeatedPlayersList = defeatedPlayersList;
    }

    /**
     * Gets the reference to the list of defeated players
     */
    public ArrayList<Player> getDefeatedPlayersList() {
        return defeatedPlayersList;
    }


    public Player getPlayerByNickname(String nickname) {
        for (Player player : playerList) {
            if (player.getNickname().equals(nickname)) {
                return player;
            }
        }
        throw new IllegalArgumentException("ERROR : Player not found");
    }

    public int getShipWidth() {
        return shipWidth;
    }

    public int getShipHeight() {
        return shipHeight;
    }


    public Ship getShipByPlayer(Player player) {
        if (playerList.contains(player)) {
            return player.getShip();
        } else throw new IllegalArgumentException("ERROR : Player not found");
    }

    public ComponentPool getComponentPool() {
        return getFlightBoard().getComponentPool();
    }

    public synchronized void defeatPlayer(Player player) {
        playerList.remove(player);
        playerNickList.remove(player.getNickname());
        defeatedPlayersList.add(player);
        randomlySetSuperUser();
        FlightRoute flightRoute = getFlightBoard().getFlightRoute();
        flightRoute.removePlayer(player);
    }

    public AttributeExtractorVisitor getAttributeExtractorVisitor() {
        return attributeExtractorVisitor;
    }

    public void setAttributeExtractorVisitor(AttributeExtractorVisitor attributeExtractorVisitor) {
        this.attributeExtractorVisitor = attributeExtractorVisitor;
    }

    public FlightRoute getFlightRoute() {
        return getFlightBoard().getFlightRoute();
    }

}
