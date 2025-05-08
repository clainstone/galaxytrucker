package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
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
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.view.CommandRegistry;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

//Questo messaggio é sempre ricevuto da tutti(ma non tutti gli attributi vengono modificati in tutti i giocatori)
//La lista di PromptReceivers serve per indicare coloro che devono vedere il prompt

/**
 * This class is a Java Bean used to transmit changes and updates to players, it can be serialized as a string of json,
 * or sent as an object with RMI network technology.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(value = {"serializedString", "receiver"})
public class MessageBean implements Serializable {
    private Game game;
    private String receiver;
    private Player player; //se esiste questo attributo allora il prompt receiver deve essere sempre e solo uno(altrimenti ambiguitá)
    private String prompt;

    /**
     * Indicates whether the game prompts all players for input or a single player indicated in receiver
     * attribute.
     */
    private Boolean isPromptForAll;

    //Drawn component from the component pool, send the entire component pool would be inefficient
    private ShipComponent drawnUncoveredTile;

    //Drawn component from the component pool, send the entire component pool would be inefficient
    private ShipComponent drawnCoveredTile;

    //Left component, it goes back in the component pool (uncovered tiles)
    private ShipComponent leftComponent;
    private GameContextBean gameContextBean;
    private Ship ship;

    //This is used to trigger timer in the view
    private Boolean triggerTimer;

    //This is used in UI logic
    private AttributeExtractorVisitor attributeExtractorVisitor;
    private FlightBoard flightBoard;

    //This is used by network to stop the listener thread listening from the controller where this message comes from
    private Boolean poisonGame;

    //Name of the state to assign to the View
    private PlayerStateName playerStateName;

    //Registry that contains all commands usable by a state to send remote commands.
    private CommandRegistry commandRegistry;


    //This is used from network modules to disconnect a player( this attributes it read in the network module)
    //This is usually sent by a controller that requested the disconnection of a player.
    private Boolean disconnect;

    /**
     * A unique identifier for this message within the system.
     * The messageId is used to distinguish individual messages
     * This can be null in cases of asynchronous updates.
     */
    private Integer messageId;


    private StatusCode statusCode;

    /**
     * No-args constructor
     */
    public MessageBean() {
    }

    public MessageBean(Player receiver) {
        this.receiver = receiver.getNickname(); //to change promptReceivers it's necessary to call setPromptReceivers
    }

    /**
     * Class constructor that does not need a Player object, but only the nickname.
     *
     * @param nickname the nickname of the player receiving this Message
     */
    public MessageBean(String nickname) {
        this.receiver = nickname;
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

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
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


    public void setTriggerTimer(Boolean triggerTimer) {
        this.triggerTimer = triggerTimer;
    }

    public Boolean getTriggerTimer() {
        return triggerTimer;
    }


    public ShipComponent getLeftComponent() {
        return leftComponent;
    }

    public void setLeftComponent(ShipComponent leaveComponent) {
        this.leftComponent = leaveComponent;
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

    public FlightBoard getFlightBoard() {
        return flightBoard;
    }

    public void setFlightBoard(FlightBoard flightBoard) {
        this.flightBoard = flightBoard;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public void setPoison(Boolean poisonGame) {
        this.poisonGame = poisonGame;
    }


    /**
     * Means that this messageBean will shut down the listener thread on the outbound queue
     */
    public Boolean getPoison() {
        return poisonGame;
    }

    public void setPlayerStateName(PlayerStateName playerStateName) {
        this.playerStateName = playerStateName;
    }

    public PlayerStateName getPlayerStateName() {
        return playerStateName;
    }

    public void setCommandRegistry(CommandRegistry commandRegistry) {
        this.commandRegistry = commandRegistry;
    }

    public CommandRegistry getCommandRegistry() {
        return commandRegistry;
    }

    public Boolean isPromptForAll() {
        return isPromptForAll;
    }

    /**
     * Sets whether a prompt should be displayed for all players.
     *
     * @param isPromptForAll a Boolean value indicating if a prompt should be displayed for all players.
     */
    public void setPromptForAll(Boolean isPromptForAll) {
        this.isPromptForAll = isPromptForAll;
    }

    /**
     * This status indicates whether a disconnect action is requested or not.
     *
     * @param disconnect a Boolean value representing the desired to disconnect that player.
     *                   If true, it indicates a disconnect action; otherwise, false.
     */
    public void setDisconnect(Boolean disconnect) {
        this.disconnect = disconnect;
    }

    /**
     * Retrieves the disconnect action of the message.
     *
     * @return a Boolean value indicating whether a disconnect action is requested.
     * If true, a disconnect action is requested; otherwise, false.
     */
    public Boolean getDisconnect() {
        return disconnect;
    }


    /**
     * Sets the message ID for this MessageBean.
     * @param messageId the unique identifier for the message, represented as an Integer.
     */
    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    /**
     * Retrieves the unique identifier for this message.
     * @return the message ID, represented as an Integer.
     */
    public Integer getMessageId() {
        return this.messageId;
    }

    /**
     * Retrieves the status code associated with this MessageBean.
     * @return the status code of this MessageBean, represented as a {@link StatusCode} enum.
     */
    public StatusCode getStatusCode() {
        return statusCode;
    }

    /**
     * Sets the status code for this MessageBean.
     * @param statusCode the status code to be assigned, represented as a {@link StatusCode} enum.
     *
     */
    public void setStatusCode(StatusCode statusCode) {
        this.statusCode = statusCode;
    }

}

