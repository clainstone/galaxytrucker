package it.polimi.ingsw.model.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.Parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Phaser;

@JsonIgnoreProperties(value = {"outboundQueue", "visitor", "gameState", "playerinTurn"})
public class Game {
    private GameState gameState;
    private Player playerinTurn;
    private FlightBoard flightBoard;
    private ArrayList<Player> playerList; //current players
    private ArrayList<Player> startingPlayersList; //players joined to this game at the beginning
    private ArrayList<Player> defeatedPlayersList; //defeated players, they cannot send set commands anymore
    private ArrayList<String> playerNickList;
    private Boolean isTrial;
    private GameContextBean gameContextBean;
    private final int shipWidth = 7;
    private final int shipHeight = 5;
    private AttributeExtractorVisitor attributeExtractorVisitor;

    /**
     * @deprecated
     */
    public Game(InputMessage startMessage, LinkedBlockingQueue<Message> outboundQueue) {
        //this.outboundQueue = outboundQueue;
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        randomlySetSuperUser();
        Phaser phaser = new Phaser(0);
        createPlayers(phaser);
        flightBoard = new FlightBoard(isTrial, this);
        gameContextBean = new GameContextBean();
        attributeExtractorVisitor = new AttributeExtractorVisitor(this);
    }

    public Game(InputMessage startMessage) {
        isTrial = Parser.parseToBoolean(startMessage.getAttributesMap().get("isTrial")); //se non é un boolean lancia IllegalArgumentException
        getPlayerNames(startMessage);
        randomlySetSuperUser();
        Phaser phaser = new Phaser(0);
        createPlayers(phaser);
        flightBoard = new FlightBoard(isTrial, this);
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
                Player createdPlayer = new Player(playerNick, this);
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

    public void computeFinalScore() {
        ArrayList<Player> playersWithLessExposedConnectors = new ArrayList<>();
        int minimumExposedConnectors = 0;
        boolean firstTime = true;
        ArrayList<Player> allPlayersThatHavePlayed = new ArrayList<>();
        allPlayersThatHavePlayed.addAll(playerList);
        allPlayersThatHavePlayed.addAll(defeatedPlayersList);
        for (Player player : allPlayersThatHavePlayed) {

            //checks arrival order
            FlightRoute flightRoute = getFlightBoard().getFlightRoute();
            int position = flightRoute.getPlayerPosition(player);
            player.addCredits(5 - position);

            //checks num of exposed connectors, only players that are still in game can obtain credits from arrival order
            if (playerList.contains(player)) {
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
                if (playerList.contains(player)) {
                    for (Goods good : goodsList) {
                        if (good.getColor().equals(GoodsColor.RED)) creditsFromSoldGoods = +4;
                        else if (good.getColor().equals(GoodsColor.YELLOW)) creditsFromSoldGoods = +3;
                        else if (good.getColor().equals(GoodsColor.GREEN)) creditsFromSoldGoods = +2;
                        else creditsFromSoldGoods = +1;
                    }
                }
                else{
                    for (Goods good : goodsList) {
                        if (good.getColor().equals(GoodsColor.RED)) creditsFromSoldGoods = +2;
                        else if (good.getColor().equals(GoodsColor.YELLOW)) creditsFromSoldGoods = +1.5;
                        else if (good.getColor().equals(GoodsColor.GREEN)) creditsFromSoldGoods = +1;
                        else creditsFromSoldGoods = +0.5;
                    }
                }
                int roundedValue = (int)Math.round(creditsFromSoldGoods);
                player.addCredits(roundedValue);
            }
        }

        //adds 2 credits to every player that won "Most beautiful ship" prize,
        for (Player player : playersWithLessExposedConnectors) {
            player.addCredits(2);
        }
    }


}
