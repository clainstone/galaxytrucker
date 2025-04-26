package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;
import it.polimi.ingsw.model.Ship.AssemblyErrorType;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

//Questo messaggio é sempre ricevuto da tutti(ma non tutti gli attributi vengono modificati in tutti i giocatori)
//La lista di PromptReceivers serve per indicare coloro che devono vedere il prompt

/**
 * This class is a Java Bean used to transmit changes and updates to players, it can be serialized as a string of json.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(value = {"serializedString", "receiver"})
public class MessageBean {
    private Game game;
    private ArrayList<String> promptReceivers;
    private Player player; //se esiste questo attributo allora il prompt receiver deve essere sempre e solo uno(altrimenti ambiguitá)
    private Integer messageId;
    private String prompt;
    private PlayerHand playerHand;
    private Map<String, PlayerState> playerStateMap;
    private Dice dice;
    private Integer timerRemainingTime;
    private Integer timerPosition;
    private Card currentCard;
    private ArrayList<String> orderOfPlayers;
    private Map<String, Integer> playersPosition;
    private SmallDeck gameDeck;
    private GameState gameState;
    private PlayerState playerState;
    private ShipComponent drawnUncoveredTile;
    private ShipComponent drawnCoveredTile;
    private ShipComponent leftComponent;
    private ShipComponent removedComponentFromShip;
    private ArrayList<ArrayList<Optional<ShipComponent>>> ShipGridConfiguration;
    private Boolean potentiallyDead;//specifico per il player
    private Boolean playerIsOnline;
    private Integer credits;
    private Boolean firstPlayer;
    private Boolean playerPos;//specifico per il player
    private Boolean droppedOut;
    private Boolean isSpectator;
    private ShipDiscart shipDiscart;
    private Float firepower;
    private Integer enginePower;
    private Integer crewMembers;
    private Integer HumanCrewMembers;
    private Boolean isPurpleAlienPresent;
    private Boolean isBrownAlienPresent;
    private Integer numOfGoods;
    private Integer batteryCharges;
    private Integer numOfExsposedConnectors;
    private ConcurrentHashMap<Coordinates, AssemblyErrorType> ErrorMap;
    private String serializedString;
    private GameContextBean gameContextBean;
    private ArrayList<String> commandList;
    private Ship ship;
    private Boolean deactivatedPlayerSetCommands;
    private Boolean triggerTimer;
    private ShipComponent newlyPlacedComponent;
    private Coordinates coordinatesOfNewlyPlacedComponent;
    private ShipComponent updatedComponent;
    private ShipComponent removedComponentDuringShipFix;
    private AttributeExtractorVisitor attributeExtractorVisitor;
    private FlightBoard flightBoard;



    /**
     * No-args constructor
     */
    public MessageBean() {
    }

    public MessageBean(Player receiver) {
        promptReceivers = new ArrayList<>();
        promptReceivers.add(receiver.getNickname()); //to change promptReceivers it's necessary to call setPromptReceivers
    }

    /**
     * Class constructor that does not need a Player object, but only the nickname.
     * @param nickname the nickname of the player receiving this Message
     */
    public MessageBean(String nickname) {
        promptReceivers = new ArrayList<>();
        promptReceivers.add(nickname);
    }


    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public void setOutPutMessage(String prompt) {
        this.prompt = prompt;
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

    public Integer getTimerRemainingTime() {
        return timerRemainingTime;
    }

    public void setTimerRemainingTime(Integer timerRemainingTime) {
        this.timerRemainingTime = timerRemainingTime;
    }

    public Integer getTimerPosition() {
        return timerPosition;
    }

    public void setTimerPosition(Integer timerPosition) {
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

    public Boolean isPotentiallyDead() {
        return potentiallyDead;
    }

    public void setPotentiallyDead(Boolean potentiallyDead) {
        this.potentiallyDead = potentiallyDead;
    }

    public Boolean isPlayerIsOnline() {
        return playerIsOnline;
    }

    public void setPlayerIsOnline(Boolean playerIsOnline) {
        this.playerIsOnline = playerIsOnline;
    }

    public Integer isCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Boolean isFirstPlayer() {
        return firstPlayer;
    }

    public void setFirstPlayer(Boolean firstPlayer) {
        this.firstPlayer = firstPlayer;
    }

    public Boolean isPlayerPos() {
        return playerPos;
    }

    public void setPlayerPos(Boolean playerPos) {
        this.playerPos = playerPos;
    }

    public Boolean isDroppedOut() {
        return droppedOut;
    }

    public void setDroppedOut(Boolean droppedOut) {
        this.droppedOut = droppedOut;
    }

    public Boolean isSpectator() {
        return isSpectator;
    }

    public void setSpectator(Boolean spectator) {
        isSpectator = spectator;
    }

    public ShipDiscart getShipDiscart() {
        return shipDiscart;
    }

    public void setShipDiscart(ShipDiscart shipDiscart) {
        this.shipDiscart = shipDiscart;
    }

    public Float getFirepower() {
        return firepower;
    }

    public void setFirepower(Float firepower) {
        this.firepower = firepower;
    }

    public Integer getEnginePower() {
        return enginePower;
    }

    public void setEnginePower(Integer enginePower) {
        this.enginePower = enginePower;
    }

    public Integer getCrewMembers() {
        return crewMembers;
    }

    public void setCrewMembers(Integer crewMembers) {
        this.crewMembers = crewMembers;
    }

    public Integer getHumanCrewMembers() {
        return HumanCrewMembers;
    }

    public void setHumanCrewMembers(Integer humanCrewMembers) {
        HumanCrewMembers = humanCrewMembers;
    }

    public Boolean isPurpleAlienPresent() {
        return isPurpleAlienPresent;
    }

    public void setPurpleAlienPresent(Boolean purpleAlienPresent) {
        isPurpleAlienPresent = purpleAlienPresent;
    }

    public Boolean isBrownAlienPresent() {
        return isBrownAlienPresent;
    }

    public void setBrownAlienPresent(Boolean brownAlienPresent) {
        isBrownAlienPresent = brownAlienPresent;
    }

    public Integer getNumOfGoods() {
        return numOfGoods;
    }

    public void setNumOfGoods(Integer numOfGoods) {
        this.numOfGoods = numOfGoods;
    }

    public Integer getBatteryCharges() {
        return batteryCharges;
    }

    public void setBatteryCharges(Integer batteryCharges) {
        this.batteryCharges = batteryCharges;
    }

    public Integer getNumOfExsposedConnectors() {
        return numOfExsposedConnectors;
    }

    public void setNumOfExsposedConnectors(Integer numOfExsposedConnectors) {
        this.numOfExsposedConnectors = numOfExsposedConnectors;
    }

    public ConcurrentHashMap<Coordinates, AssemblyErrorType> getErrorMap() {
        return ErrorMap;
    }

    public void setErrorMap(ConcurrentHashMap<Coordinates, AssemblyErrorType> errorMap) {
        ErrorMap = errorMap;
    }

    public String getSerializedString() {
        return serializedString;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Gets the list of commands available to the specified player in this state.
     */
    public ArrayList<String> getCommandList() {
        return commandList;
    }

    /**
     * Sets the updated commandList to send to the specified player client
     *
     * @param commandList
     */
    public void setCommandList(ArrayList<String> commandList) {
        this.commandList = commandList;
    }

    /**
     * Sets the updated ship to send to the specified player client
     *
     * @param ship
     */
    public void setShip(Ship ship) {
        this.ship = ship;
    }

    /**
     * Gets the ship available to the specified player in this state.
     *
     * @return
     */
    public Ship getShip() {
        return ship;
    }


    /**
     * Serialize this class attributes. This needs to be used right before <code>sendMessage</code> in order to send
     * this class to network module
     *
     * @throws JsonMappingException    if the serialization didn't end as expected
     * @throws JsonProcessingException if the serialization didn't end as expected
     */
    public void serialize() throws JsonMappingException, JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        serializedString = mapper.registerModule(new Jdk8Module()).writeValueAsString(this);
    }

    //Debug
    public void serializeAndPrint() throws JsonMappingException, JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        System.out.println(mapper.registerModule(new Jdk8Module()).writeValueAsString(this) + "\n\n");
    }


    /**
     * Gets the current GameContextBean used to memorize temporary variables like cards processing status
     */
    public GameContextBean getGameContextBean() {
        return gameContextBean;
    }

    /**
     * Sets the GameContextBean that is used to store temporary game variables, such as Card processing status.
     */
    public void setGameContextBean(GameContextBean gameContextBean) {
        this.gameContextBean = gameContextBean;
    }

    /**
     * Gets the list of players that will receive the prompt indicated in this message
     */
    public ArrayList<String> getPromptReceivers() {
        return promptReceivers;
    }

    /**
     * Sets the list of player that will receive the prompt indicated in this message
     */
    public void setPromptReceivers(ArrayList<String> promptReceivers) {
        this.promptReceivers = promptReceivers;
    }

    /**
     * If the given param is true, deactivate player possibility to send other commands to server, he has lost this game
     */
    public void setDeactivatedPlayerSetCommands(boolean deactivatedPlayerSetCommands) {
        this.deactivatedPlayerSetCommands = deactivatedPlayerSetCommands;
    }

    /**
     * Gets if the player possibility to send messages to the server has been deactivated
     */
    public Boolean getDeactivatedPlayerSetCommands() {
        return deactivatedPlayerSetCommands;
    }

    /**
     * Adds the command to the list of possible command for the specified player
     */
    public void addCommand(String command) {
        if (commandList == null) {
            commandList = new ArrayList<>();
            commandList.add(command);
            return;
        }
        commandList.add(command);
    }

    public void setTriggerTimer(Boolean triggerTimer) {
        this.triggerTimer = triggerTimer;
    }

    public Boolean getTriggerTimer() {
        return triggerTimer;
    }

    public void setNewlyPlacedComponent(ShipComponent newlyPlacedComponent) {
        this.newlyPlacedComponent = newlyPlacedComponent;
    }

    public ShipComponent getNewlyPlacedComponent() {
        return newlyPlacedComponent;
    }

    public void setCoordinatesOfNewlyPlacedComponent(Coordinates coordinatesOfNewlyPlacedComponent) {
        this.coordinatesOfNewlyPlacedComponent = coordinatesOfNewlyPlacedComponent;
    }

    public Coordinates getCoordinatesOfNewlyPlacedComponent() {
        return coordinatesOfNewlyPlacedComponent;
    }

    public ShipComponent getLeftComponent() {
        return leftComponent;
    }

    public void setLeftComponent(ShipComponent leaveComponent) {
        this.leftComponent = leaveComponent;
    }

    public ShipComponent getRemovedComponentFromShip(){
        return removedComponentFromShip;
    }

    public void setRemovedComponentFromShip(ShipComponent removedComponentFromShip) {
        this.removedComponentFromShip = removedComponentFromShip;
    }

    public ShipComponent getUpdatedComponentFromShip(){
        return updatedComponent;
    }

    public void setUpdatedComponentFromShip(ShipComponent updatedComponentFromShip) {
        this.updatedComponent =updatedComponentFromShip;
    }

    public ShipComponent getRemovedComponentDuringShipFix(){
        return removedComponentDuringShipFix;
    }

    public void setRemovedComponentDuringShipFix(ShipComponent removedComponentDuringShipFix) {
        this.removedComponentDuringShipFix = removedComponentDuringShipFix;
    }

    public AttributeExtractorVisitor getAttributeExtractorVisitor() {
        return attributeExtractorVisitor;
    }

    public void setAttributeExtractorVisitor(AttributeExtractorVisitor attributeExtractorVisitor) {
        this.attributeExtractorVisitor = attributeExtractorVisitor;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public FlightBoard getFlightBoard() {
        return flightBoard;
    }

    public void setFlightBoard(FlightBoard flightBoard) {
        this.flightBoard = flightBoard;
    }
}

