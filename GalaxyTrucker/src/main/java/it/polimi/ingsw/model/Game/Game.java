package it.polimi.ingsw.model.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.Parser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Phaser;

@JsonIgnoreProperties(value = {"outboundQueue", "visitor", "gameState", "playerinTurn"})
public class Game implements Serializable {
    private transient GameState gameState;
    private FlightBoard flightBoard;

    //REFACTORING : Devi rendere atomiche le transazioni su activePlayerList e defeatedPlayerList e playerNickList.
    private ArrayList<Player> activePlayerList; //current players
    private ArrayList<Player> defeatedPlayersList; //defeated players, they cannot send set commands anymore
    private ArrayList<String> playerNickList;


    private Boolean isTrial;
    private GameContextBean gameContextBean;
    private final int shipWidth = 7;
    private final int shipHeight = 5;
    private AttributeExtractorVisitor attributeExtractorVisitor;

    private int numOfPlayers;
    private static Logger logger = LogManager.getLogger(Game.class);

    /**
     * @deprecated
     */
    public Game(InputCommand startMessage, LinkedBlockingQueue<MessageBean> outboundQueue) {
        //this.outboundQueue = outboundQueue;
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        randomlySetSuperUser();
        Phaser phaser = new Phaser(0);
        createPlayers(phaser);
        flightBoard = new FlightBoard(isTrial, this);
        gameContextBean = new GameContextBean();
        attributeExtractorVisitor = new AttributeExtractorVisitor(this);
        numOfPlayers = activePlayerList.size();
        logger.debug("The game has been created");
    }

    public Game(InputCommand startMessage) {
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        randomlySetSuperUser();
        Phaser phaser = new Phaser(0);
        createPlayers(phaser);
        flightBoard = new FlightBoard(isTrial, this);
        gameContextBean = new GameContextBean();
        attributeExtractorVisitor = new AttributeExtractorVisitor(this);
        numOfPlayers = activePlayerList.size();
        logger.debug("The game has been created");
    }


    public Game() {
    }

    public FlightBoard getFlightBoard() {
        return flightBoard;
    }

    public synchronized ArrayList<Player> getActivePlayerList() {
        return activePlayerList;
    }

    public void setActivePlayerList(ArrayList<Player> activePlayerList) {
        if (!activePlayerList.isEmpty()) {
            this.activePlayerList = activePlayerList;
        }
    }

    public void removePlayer(Player player) {
        activePlayerList.remove(player);
    }

    public void setFlightBoard(FlightBoard flightBoard) {
        this.flightBoard = flightBoard;
    }

    public void addPlayer(Player player) {
        activePlayerList.add(player);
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
     * @param inputCommand the message from which retrieves name
     */
    private void getPlayerNames(InputCommand inputCommand) {
        playerNickList = new ArrayList<String>();
        HashMap<String, String> attributesMap;
        attributesMap = inputCommand.getAttributesMap();
        activePlayerList = new ArrayList<>();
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
        activePlayerList = new ArrayList<>();
        for (String playerNick : playerNickList) {
            new Thread(() -> {
                Player createdPlayer = new Player(playerNick, this);
                activePlayerList.add(createdPlayer);
            }).start();
        }
    }

    /**
     * Sets a random super user in order to be fair with players, the first player don't need to be necessarily the
     * super user
     */
    private void randomlySetSuperUser() {
        Random rand = new Random();
        int randomNum = rand.nextInt(playerNickList.size());
        for (int i = 0; i < activePlayerList.size(); i++) {
            if (i == randomNum) {
                activePlayerList.get(i).setIsSuperUser(true);
            } else {
                activePlayerList.get(i).setIsSuperUser(false);
            }
        }

    }


    /**
     * @return if this is a trial game
     */
    public boolean isTrial() {
        return isTrial;
    }


    /**
     * Retrieves the map of player positions
     */
    public Map<String, Integer> getPlayerPositions() {
        Map<String, Integer> playerPositions = new HashMap<>();
        for (Player player : activePlayerList) {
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


    /**
     * Sets the list of defeated players
     */
    public void setDefeatedPlayersList(ArrayList<Player> defeatedPlayersList) {
        this.defeatedPlayersList = defeatedPlayersList;
    }

    /**
     * Gets the reference to the list of defeated players
     */
    public synchronized ArrayList<Player> getDefeatedPlayersList() {
        return defeatedPlayersList;
    }

    /**
     * Retrieves a Player instance by its nickname. Searches both the list of active
     * players and the list of defeated players. If no player with the given nickname
     * is found, logs an error message and returns null.
     * @param nickname the unique nickname identifying the player to be retrieved
     * @return the Player instance corresponding to the specified nickname, or null
     *         if no such player is found
     */
    public synchronized Player getPlayerByNickname(String nickname) {
        for (Player player : activePlayerList) {
            if (player.getNickname().equals(nickname)) {
                return player;
            }
        }
        for(Player player : defeatedPlayersList) {
            if (player.getNickname().equals(nickname)) {
                return player;
            }
        }
        logger.error("Player with Nickname " + nickname + " not found");
        return null;
    }

    public int getShipWidth() {
        return shipWidth;
    }

    public int getShipHeight() {
        return shipHeight;
    }


    public Ship getShipByPlayer(Player player) {
        if (activePlayerList.contains(player)) {
            return player.getShip();
        }
        else if(defeatedPlayersList.contains(player)) {
            return player.getShip();
        }
        else throw new IllegalArgumentException("ERROR : Player not found");
    }

    public ComponentPool getComponentPool() {
        return getFlightBoard().getComponentPool();
    }

    public synchronized void defeatPlayer(Player player) {
        activePlayerList.remove(player);
        playerNickList.remove(player.getNickname());
        defeatedPlayersList.add(player);
        FlightRoute flightRoute = getFlightBoard().getFlightRoute();
        flightRoute.removePlayer(player.getNickname());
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

    /**
     * Checks when a player should be eliminated or not. This function returns true every time a player has been doubled
     * or when he has no sufficient humans in his ship.
     *
     * @return true if the player should be eliminated
     */
    public boolean lossCheck(Player player) {
        Ship ship = getShipByPlayer(player);
        boolean found = false;
        ArrayList<Cabin> cabins = ship.getCabins();
        if (cabins.isEmpty()) return true;
        for (Cabin cabin : cabins) {
            if (!cabin.getCrewMembers().isEmpty()) {
                found = true;
                break;
            }
        }
        if (!found) return true;
        return getFlightBoard().checkDoubled(player);
    }

    /**
     * Retrieves the number of players participating in the game.
     * @return the total count of players in the game
     */
    public int getNumOfPlayers(){
        return numOfPlayers;
    }

    public void computeFinalScore() {
        ArrayList<Player> playersWithLessExposedConnectors = new ArrayList<>();
        int minimumExposedConnectors = 0;
        boolean firstTime = true;
        ArrayList<Player> allPlayersThatHavePlayed = new ArrayList<>();
        allPlayersThatHavePlayed.addAll(activePlayerList);
        allPlayersThatHavePlayed.addAll(defeatedPlayersList);
        for (Player player : allPlayersThatHavePlayed) {

            //checks arrival order
            FlightRoute flightRoute = getFlightBoard().getFlightRoute();
            int position = flightRoute.getPlayerPosition(player.getNickname());
            player.addCredits(5 - position);

            //checks num of exposed connectors, only players that are still in game can obtain credits from arrival order
            if (activePlayerList.contains(player)) {
                if (firstTime) {
                    minimumExposedConnectors = getShipByPlayer(player).getNumOfExposedConnectors();
                    firstTime = false;
                    playersWithLessExposedConnectors.add(player);
                } else {
                    if (getShipByPlayer(player).getNumOfExposedConnectors() < minimumExposedConnectors) {
                        minimumExposedConnectors = getShipByPlayer(player).getNumOfExposedConnectors();
                        playersWithLessExposedConnectors.clear();
                        playersWithLessExposedConnectors.add(player);
                    } else if (getShipByPlayer(player).getNumOfExposedConnectors() == minimumExposedConnectors) {
                        playersWithLessExposedConnectors.add(player);
                    }
                }
            }

            //checks num of discarded components
            int discardedComponents = getShipByPlayer(player).getShipdiscart().getNumOfComponents();
            player.addCredits(-discardedComponents);

            //checks remaining goods
            ArrayList<CargoBay> cargoBayList = getShipByPlayer(player).getCargoBays();
            double creditsFromSoldGoods = 0;
            for (CargoBay cargoBay : cargoBayList) {
                ArrayList<Goods> goodsList = cargoBay.getGoods();
                if (activePlayerList.contains(player)) {
                    for (Goods good : goodsList) {
                        if (good.getColor().equals(GoodsColor.RED)) creditsFromSoldGoods = +4;
                        else if (good.getColor().equals(GoodsColor.YELLOW)) creditsFromSoldGoods = +3;
                        else if (good.getColor().equals(GoodsColor.GREEN)) creditsFromSoldGoods = +2;
                        else creditsFromSoldGoods = +1;
                    }
                } else {
                    for (Goods good : goodsList) {
                        if (good.getColor().equals(GoodsColor.RED)) creditsFromSoldGoods = +2;
                        else if (good.getColor().equals(GoodsColor.YELLOW)) creditsFromSoldGoods = +1.5;
                        else if (good.getColor().equals(GoodsColor.GREEN)) creditsFromSoldGoods = +1;
                        else creditsFromSoldGoods = +0.5;
                    }
                }
                int roundedValue = (int) Math.round(creditsFromSoldGoods);
                player.addCredits(roundedValue);
            }
        }

        //adds 2 credits to every player that won "Most beautiful ship" prize,
        for (Player player : playersWithLessExposedConnectors) {
            player.addCredits(2);
        }
    }

    /**
     * Retrieves the name of the first player in the current game's player order list.
     * This name represents the initial player for the game session.
     * @return the name of the first player in the players order list
     */
    public String getFirstPlayerName() {
      return getFlightRoute().getFirstPlayer();
    }


}
