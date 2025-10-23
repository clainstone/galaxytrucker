package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonInclude;
import it.polimi.ingsw.client.CommandRegistry;
import it.polimi.ingsw.client.LocalModelUpdater;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * This class is a Java Bean used to transmit changes and updates to players
 * All value must be reference type and not primitive type, to
 * check their nullity in the client, in  {@link LocalModelUpdater#update(MessageBean)}}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MessageBean implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Game game;

    //This is used only by the network module to send a message to a specific player.
    private String receiver;

    //If the playerState, the prompt, the command registry, the status code or the messageID are not null then are updated
    //only for this player when the message is received in the client.
    private String privateInfoReceiver;
    private Player player; //se esiste questo attributo allora il prompt receiver deve essere sempre e solo uno(altrimenti ambiguitá)
    private String prompt;

    /**
     * Indicates whether the game prompts all players for input or a single player indicated in the receiver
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

    //This is used to trigger timer in the client
    private Boolean triggerTimer;

    //This is used in UI logic
    private AttributeExtractorVisitor attributeExtractorVisitor;
    private FlightBoard flightBoard;

    //This is used to kill the game.
    private Boolean poisonGame;

    //Name of the state to assign to the View
    private PlayerStateName playerStateName;

    //Registry that contains all commands usable by a state to send remote commands.
    private CommandRegistry commandRegistry;


    //This is used from network modules to disconnect a player( this attributes it read in the network module)
    //This boolean needs a receiver to be used. So every time that this is true also the attribute 'receiver' needs to
    //be non null.
    private Boolean disconnect;

    /**
     * A unique identifier for this message within the system.
     * The messageId is used to distinguish individual messages
     * This can be null in cases of asynchronous updates.
     */
    private Integer messageId;

    //Status code sent back. This is the same that the player sent in the input message.
    //This can be empty in case of asynchronous updates.
    private StatusCode statusCode;

    //The event registry used to store events logged during the game flow
    private EventRegistry eventRegistry;

    //List of events to be transmitted to all clients in a given game
    private ArrayList<Event> eventList;


    /*
    A player that has been defeated a need to be moved locally from the list of active player to the
    list of defeated player. This is way more efficient than sending the entire list of active players to the client
    every time a player is defeated.
     */
    private String defeatedPlayer;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * No-args constructor
     */
    public MessageBean() {
    }

    public MessageBean(Player receiver) {
        this.privateInfoReceiver = receiver.getNickname(); //to change promptReceivers it's necessary to call setPromptReceivers
    }

    /**
     * Class constructor that does not need a Player object, but only the nickname.
     *
     * @param nickname the nickname of the player receiving this Message. This method sets the prompt receiver
     */
    public MessageBean(String nickname) {
        this.privateInfoReceiver = nickname;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public Boolean isPromptForAll() {
        return isPromptForAll;
    }

    /**
     * Adds the given event to the list of events associated with this MessageBean.
     *
     * @param event the event to be added to the list of events associated with this MessageBean.
     */
    public void addEvent(Event event) {
        if (eventList == null) {
            eventList = new ArrayList<>();
        }
        eventList.add(event);
    }

/*================================GETTERS AREA==================================*/
    public String getPrompt() {
        return prompt;
    }

    public ShipComponent getDrawnUncoveredTile() {
        return drawnUncoveredTile;
    }

    public ShipComponent getDrawnCoveredTile() {
        return drawnCoveredTile;
    }

    public Game getGame() {
        return this.game;
    }

    /**
     * Gets the current GameContextBean used to memorize temporary variables like cardsLevelTwo processing status
     */
    public GameContextBean getGameContextBean() {
        return gameContextBean;
    }

    public Boolean getTriggerTimer() {
        return triggerTimer;
    }

    public ShipComponent getLeftComponent() {
        return leftComponent;
    }

    public AttributeExtractorVisitor getAttributeExtractorVisitor() {
        return attributeExtractorVisitor;
    }

    public Player getPlayer() {
        return player;
    }

    public FlightBoard getFlightBoard() {
        return flightBoard;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getPrivateInfoReceiver() {
        return privateInfoReceiver;
    }

    /**
     * Means that this messageBean will shut down the listener thread on the outbound queue
     */
    public Boolean getPoison() {
        return poisonGame;
    }

    public PlayerStateName getPlayerStateName() {
        return playerStateName;
    }

    public CommandRegistry getCommandRegistry() {
        return commandRegistry;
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
     * Retrieves the unique identifier for this message.
     *
     * @return the message ID, represented as an Integer.
     */
    public Integer getMessageId() {
        return this.messageId;
    }

    /**
     * Retrieves the status code associated with this MessageBean.
     *
     * @return the status code of this MessageBean, represented as a {@link StatusCode} enum.
     */
    public StatusCode getStatusCode() {
        return statusCode;
    }

    /**
     * Gets the event list associated with this MessageBean.
     *
     * @return the event list associated with this MessageBean.
     */
    public ArrayList<Event> getEventList() {
        return eventList;
    }

    /**
     * Gets the event registry associated with this MessageBean.
     *
     * @return the event registry associated with this MessageBean.
     */
    public EventRegistry getEventRegistry() {
        return eventRegistry;
    }

//*================================SETTERS AREA==================================*/
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    /**
     * Sets the drawn uncovered tile component. This will be used to update the local model of the client
     *
     * @param drawnUncoveredTile the drawn-uncovered tile component to be updated in the local model of the client.
     */
    public void setDrawnUncoveredTile(ShipComponent drawnUncoveredTile) {
        this.drawnUncoveredTile = drawnUncoveredTile.clone();
    }

    /**
     * Sets the drawn covered tile component. This will be used to update the local model of the client
     *
     * @param drawnCoveredTile the drawn-covered tile component to be updated in the local model of the client.
     */
    public void setDrawnCoveredTile(ShipComponent drawnCoveredTile) {
        this.drawnCoveredTile = drawnCoveredTile.clone();
    }

    public void setGame(Game game) {
        this.game = game.clone();
    }

    /**
     * Sets the GameContextBean that is used to store temporary game variables, such as Card processing status.
     */
    public void setGameContextBean(GameContextBean gameContextBean) {
        this.gameContextBean = gameContextBean.clone();
    }

    /**
     * Trigger the local timer of the client in order to be started
     *
     * @param triggerTimer a boolean value indicating if the timer should be triggered or not.
     */
    public void setTriggerTimer(Boolean triggerTimer) {
        this.triggerTimer = triggerTimer;
    }

    public void setLeftComponent(ShipComponent leaveComponent) {
        this.leftComponent = leaveComponent.clone();
    }

    public void setAttributeExtractorVisitor(AttributeExtractorVisitor attributeExtractorVisitor) {
        this.attributeExtractorVisitor = attributeExtractorVisitor.clone();
    }

    public void setPlayer(Player player) {
        this.player = player.clone();
    }

    public void setFlightBoard(FlightBoard flightBoard) {
        this.flightBoard = flightBoard.clone();
    }

    /**
     * Sets the receiver of this message.
     *
     * @param receiver the nickname of the player to which this message should be sent.
     */
    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public void setPoison(Boolean poisonGame) {
        this.poisonGame = poisonGame;
    }

    public void setPlayerStateName(PlayerStateName playerStateName) {
        this.playerStateName = playerStateName;
    }

    public void setCommandRegistry(CommandRegistry commandRegistry) {
        this.commandRegistry = commandRegistry;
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
     * Sets the message ID for this MessageBean.
     *
     * @param messageId the unique identifier for the message, represented as an Integer.
     */
    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    /**
     * Sets the status code for this MessageBean.
     *
     * @param statusCode the status code to be assigned, represented as a {@link StatusCode} enum.
     */
    public void setStatusCode(StatusCode statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * Sets and clone the event registry associated with this MessageBean.
     *
     * @param eventRegistry the event registry to be associated with this MessageBean.
     */
    public void setEventRegistryAndClone(EventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry.clone();
    }


}

