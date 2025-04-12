package it.polimi.ingsw.messages;

import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.GameState;
import it.polimi.ingsw.model.Ship.AssemblyErrorType;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.board.Dice;
import it.polimi.ingsw.model.card.Card;
import it.polimi.ingsw.model.card.CardsLivePropertiesBean;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.deck.SmallDeck;
import it.polimi.ingsw.model.player.PlayerHand;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MessageBean extends Message {
    private String receiver;
    private String outPutMessage;
    private PlayerHand playerHand;
    private Map<String, PlayerState> playerStateMap;
    private Dice dice;
    private int timerRemainingTime;
    private int timerPosition;
    private Card currentCard;
    private ArrayList<String> orderOfPlayers;
    private Map<String, Integer> playersPosition;
    private SmallDeck gameDeck;
    private GameState gameState;
    private PlayerState playerState;
    private CardsLivePropertiesBean cardsLivePropertiesBean;
    private ShipComponent drawnUncoveredTile;
    private ShipComponent drawnCoveredTile;
    private ArrayList<ArrayList<Optional<ShipComponent>>> ShipGridConfiguration;
    private boolean potentiallyDead;//specifico per il player
    private boolean playerIsOnline;
    private boolean credits;
    private boolean firstPlayer;
    private boolean playerPos;//specifico per il player
    private boolean droppedOut;
    private boolean isSpectator;
    private ShipDiscart shipDiscart;
    private float firepower;
    private int enginePower;
    private int crewMembers;
    private int HumanCrewMembers;
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;
    private int numOfGoods;
    private int batteryCharges;
    private int numOfExsposedConnectors;
    private ConcurrentHashMap<Coordinates, AssemblyErrorType> ErrorMap;

    /**
     No-args constructor
     */
    public MessageBean() {
    }

    public MessageBean(String type, String sender, String receiver) {
        super("MESSAGE_BEAN", "SERVER");
        this.receiver = receiver;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getOutPutMessage() {
        return outPutMessage;
    }

    public void setOutPutMessage(String outPutMessage) {
        this.outPutMessage = outPutMessage;
    }

    public PlayerHand getPlayerHand() {
        return playerHand;
    }

    public void setPlayerHand(PlayerHand playerHand) {
        this.playerHand = playerHand;
    }

    public Map<String, PlayerState> getPlayerStateMap() {
        return playerStateMap;
    }

    public void setPlayerStateMap(Map<String, PlayerState> playerStateMap) {
        this.playerStateMap = playerStateMap;
    }

    public Dice getDice() {
        return dice;
    }

    public void setDice(Dice dice) {
        this.dice = dice;
    }

    public int getTimerRemainingTime() {
        return timerRemainingTime;
    }

    public void setTimerRemainingTime(int timerRemainingTime) {
        this.timerRemainingTime = timerRemainingTime;
    }

    public int getTimerPosition() {
        return timerPosition;
    }

    public void setTimerPosition(int timerPosition) {
        this.timerPosition = timerPosition;
    }

    public Card getCurrentCard() {
        return currentCard;
    }

    public void setCurrentCard(Card currentCard) {
        this.currentCard = currentCard;
    }

    public ArrayList<String> getOrderOfPlayers() {
        return orderOfPlayers;
    }

    public void setOrderOfPlayers(ArrayList<String> orderOfPlayers) {
        this.orderOfPlayers = orderOfPlayers;
    }

    public Map<String, Integer> getPlayersPosition() {
        return playersPosition;
    }

    public void setPlayersPosition(Map<String, Integer> playersPosition) {
        this.playersPosition = playersPosition;
    }

    public SmallDeck getGameDeck() {
        return gameDeck;
    }

    public void setGameDeck(SmallDeck gameDeck) {
        this.gameDeck = gameDeck;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public CardsLivePropertiesBean getCardsLivePropertiesBean() {
        return cardsLivePropertiesBean;
    }

    public void setCardsLivePropertiesBean(CardsLivePropertiesBean cardsLivePropertiesBean) {
        this.cardsLivePropertiesBean = cardsLivePropertiesBean;
    }

    public ShipComponent getDrawnUncoveredTile() {
        return drawnUncoveredTile;
    }

    public void setDrawnUncoveredTile(ShipComponent drawnUncoveredTile) {
        this.drawnUncoveredTile = drawnUncoveredTile;
    }

    public ShipComponent getDrawnCoveredTile() {
        return drawnCoveredTile;
    }

    public void setDrawnCoveredTile(ShipComponent drawnCoveredTile) {
        this.drawnCoveredTile = drawnCoveredTile;
    }

    public ArrayList<ArrayList<Optional<ShipComponent>>> getShipGridConfiguration() {
        return ShipGridConfiguration;
    }

    public void setShipGridConfiguration(ArrayList<ArrayList<Optional<ShipComponent>>> shipGridConfiguration) {
        ShipGridConfiguration = shipGridConfiguration;
    }

    public boolean isPotentiallyDead() {
        return potentiallyDead;
    }

    public void setPotentiallyDead(boolean potentiallyDead) {
        this.potentiallyDead = potentiallyDead;
    }

    public boolean isPlayerIsOnline() {
        return playerIsOnline;
    }

    public void setPlayerIsOnline(boolean playerIsOnline) {
        this.playerIsOnline = playerIsOnline;
    }

    public boolean isCredits() {
        return credits;
    }

    public void setCredits(boolean credits) {
        this.credits = credits;
    }

    public boolean isFirstPlayer() {
        return firstPlayer;
    }

    public void setFirstPlayer(boolean firstPlayer) {
        this.firstPlayer = firstPlayer;
    }

    public boolean isPlayerPos() {
        return playerPos;
    }

    public void setPlayerPos(boolean playerPos) {
        this.playerPos = playerPos;
    }

    public boolean isDroppedOut() {
        return droppedOut;
    }

    public void setDroppedOut(boolean droppedOut) {
        this.droppedOut = droppedOut;
    }

    public boolean isSpectator() {
        return isSpectator;
    }

    public void setSpectator(boolean spectator) {
        isSpectator = spectator;
    }

    public ShipDiscart getShipDiscart() {
        return shipDiscart;
    }

    public void setShipDiscart(ShipDiscart shipDiscart) {
        this.shipDiscart = shipDiscart;
    }

    public float getFirepower() {
        return firepower;
    }

    public void setFirepower(float firepower) {
        this.firepower = firepower;
    }

    public int getEnginePower() {
        return enginePower;
    }

    public void setEnginePower(int enginePower) {
        this.enginePower = enginePower;
    }

    public int getCrewMembers() {
        return crewMembers;
    }

    public void setCrewMembers(int crewMembers) {
        this.crewMembers = crewMembers;
    }

    public int getHumanCrewMembers() {
        return HumanCrewMembers;
    }

    public void setHumanCrewMembers(int humanCrewMembers) {
        HumanCrewMembers = humanCrewMembers;
    }

    public boolean isPurpleAlienPresent() {
        return isPurpleAlienPresent;
    }

    public void setPurpleAlienPresent(boolean purpleAlienPresent) {
        isPurpleAlienPresent = purpleAlienPresent;
    }

    public boolean isBrownAlienPresent() {
        return isBrownAlienPresent;
    }

    public void setBrownAlienPresent(boolean brownAlienPresent) {
        isBrownAlienPresent = brownAlienPresent;
    }

    public int getNumOfGoods() {
        return numOfGoods;
    }

    public void setNumOfGoods(int numOfGoods) {
        this.numOfGoods = numOfGoods;
    }

    public int getBatteryCharges() {
        return batteryCharges;
    }

    public void setBatteryCharges(int batteryCharges) {
        this.batteryCharges = batteryCharges;
    }

    public int getNumOfExsposedConnectors() {
        return numOfExsposedConnectors;
    }

    public void setNumOfExsposedConnectors(int numOfExsposedConnectors) {
        this.numOfExsposedConnectors = numOfExsposedConnectors;
    }

    public ConcurrentHashMap<Coordinates, AssemblyErrorType> getErrorMap() {
        return ErrorMap;
    }

    public void setErrorMap(ConcurrentHashMap<Coordinates, AssemblyErrorType> errorMap) {
        ErrorMap = errorMap;
    }



}
