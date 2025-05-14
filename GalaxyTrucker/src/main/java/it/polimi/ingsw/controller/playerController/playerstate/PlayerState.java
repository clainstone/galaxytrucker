package it.polimi.ingsw.controller.playerController.playerstate;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;

/**
 * Represents the abstract base class for various player states in the game. It manages
 * the transition logic, command initialization, and communication between the
 * player and the game controller.
 */
public abstract class PlayerState {
    protected Game game;
    protected PlayerStateName playerStateName;
    private HashMap<CommandName, Command> commandByName;
    protected PlayerFiniteStateMachine playerFiniteStateMachine;
    private CommandRegistry commandRegistry;
    protected GameController gameController;
    protected MessageBean messageBean;
    /**
     * This indicates the offset between coordinates used in this application logic, and coordinates used in the
     * original game
     */
    private static int X_OFFSET = 4;
    private static int Y_OFFSET = 5;


    protected static Logger logger = LogManager.getLogger(PlayerState.class);

    /**
     * Constructs a new PlayerState instance with the specified game, player finite state machine,
     * and state name. Initializes the internal command registry, prepares the state-specific context,
     * and triggers an automatic action if the player is offline.
     *
     * @param game                     the Game object associated with this player state
     * @param playerFiniteStateMachine the finite state machine controlling the player's state transitions
     * @param playerStateName          the name of the current player state
     */
    public PlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        this.game = game;
        commandByName = new HashMap<>();
        this.gameController = playerFiniteStateMachine.getGameController();
        this.playerStateName = playerStateName;
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        commandRegistry = new CommandRegistry();
        prepareContext();
        if (!playerFiniteStateMachine.getPlayer().isOnline()) automaticAction();
    }


    /**
     * Sends a message to the game controller for further processing.
     *
     * @param messageBean the MessageBean object containing the message(deltas) to be sent.
     */
    private void send(MessageBean messageBean) {
        playerFiniteStateMachine.getGameController().sendMessage(messageBean);
    }

    /**
     * Sends a message to all players in the game by setting the prompt flag to indicate
     * that all players should receive the prompt
     *
     * @param messageBean the MessageBean object containing the message(deltas) to be sent to all players.
     */
    protected void sendToAll(MessageBean messageBean) {
        messageBean.setPromptForAll(true); //getPlayerNickList restituisce la lista di tutti i giocatori in gioco
        send(messageBean);
    }

    /**
     * Processes an input command sent by a player. If the command exists in the command map,
     * it is executed. Otherwise, an invalid command message is sent to the player.
     *
     * @param message the InputCommand object containing the command and its associated details.
     */
    public void acceptMessage(InputCommand message) {
        if (commandByName.containsKey(message.getCommand())) {
            //Initialize the messageBean to send to the player
            this.messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
            this.messageBean.setMessageId(message.getMessageId());

            //Gets the command from the command map
            Command command = commandByName.get(message.getCommand());

            //executes the command
            command.execute(message);
        } else {
            MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
            messageBean.setMessageId(message.getMessageId());
            messageBean.setPrompt("Invalid command, try again");
            send(messageBean);
            logger.debug("Player :" + playerFiniteStateMachine.getPlayer().getNickname() + "inserted an invalid command :" + message.getCommand());
        }
    }

    /**
     * Retrieves the player associated with the player
     * finite state machine.
     *
     * @return the Player instance linked to the player finite state machine
     */
    protected Player getPlayer() {
        return playerFiniteStateMachine.getPlayer();
    }

    /**
     * Retrieves the nickname of the player associated with the
     * player finite state machine.
     *
     * @return the nickname of the player as a String
     */
    protected String getPlayerNick() {
        return getPlayer().getNickname();
    }

    /**
     * Clears the current command map associated with this state. This is useful
     * during state transitions or reinitialization when the existing commands
     * tied to a player's state need to be reset.
     */
    protected void clearCommandMap() {
        commandByName.clear();
    }

    /**
     * This method creates a new MessageBean instance associated with the player's
     * nickname, initializes state-specific commands, sets the name of the current
     * player state, and assigns the command registry before sending the message.
     * It serves as a utility for handling state transitions and communicating
     * changes effectively.
     */
    private void prepareContext() {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer().getNickname());
        initializeCommands(messageBean);
        setStateName(messageBean);
        setCommandRegistry(messageBean);
        updatePlayerField(messageBean);
        send(messageBean);
    }

    /**
     * Initializes the command map and registers commands specific to the current state.
     * This method is called during the setup of the player's state and is expected to define
     * and configure all necessary commands associated with this state.
     * @param messageBean the MessageBean object used to initialize and register
     *                    commands associated with the current state
     */
    protected abstract void initializeCommands(MessageBean messageBean);

    /**
     * Registers a command and its associated definition within the command map and command registry.
     * This should be used in every implementation of {@code initializeCommands} method.
     *
     * @param commandDefinition the definition of the command, including metadata such as its name, hints, and keys
     * @param command           the command instance to be associated with the specified definition
     */
    protected void initializeCommand(CommandDefinition commandDefinition, Command command) {
        commandRegistry.addCommand(commandDefinition);
        commandByName.put(commandDefinition.getName(), command);
    }

    /**
     * Updates the player information in the specified MessageBean instance by
     * associating it with the player instance in the server
     * @param messageBean the MessageBean instance to be sent to the player as a delta
     */
    protected void updatePlayerField(MessageBean messageBean) {
        messageBean.setPlayer(getPlayer());
    }

    /**
     * Sets the state name for the specified message bean.
     *
     * @param messageBean the MessageBean object for which the state name will be set(this will cause a state transition
     *                    in the client)
     */
    private void setStateName(MessageBean messageBean) {
        messageBean.setPlayerStateName(playerStateName);
    }

    /**
     * Assigns the command registry to the specified MessageBean instance.
     *
     * @param messageBean the MessageBean instance to which the command registry will be set
     */
    private void setCommandRegistry(MessageBean messageBean) {
        messageBean.setCommandRegistry(commandRegistry);
    }

    public void timerCallBack() {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
        messageBean.setPrompt("Timer has elapsed");
        send(messageBean);
    }


    /**
     * Executes the automatic action associated with the current player state.
     * This abstract method is intended to define behavior of the action to perform
     * when the player crashed
     */
    protected abstract void automaticAction();


    /**
     * Starts a new timer within the current game context. The method manages the state
     * of the timer, ensures that it cannot be started beyond its maximum allowed position,
     * and handles exceptions if the timer is already running.
     * @param inputCommand the input command received from a client, encapsulating
     *                     relevant information such as the sender and attributes for the command
     */
    protected void StartNewTimerCommand(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("The timer is on the last slot, you can't start it again");
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                send(messageBean);
            } else {
                try {
                    gameController.getTimer().start();
                    messageBean.setTriggerTimer(true);
                    int oldValue = gameContextBean.getCurrentTimerPosition();
                    gameContextBean.setCurrentTimerPosition(oldValue + 1);
                    messageBean.setStatusCode(StatusCode.OK);
                    messageBean.setGameContextBean(gameContextBean);
                    messageBean.setPrompt("You started the timer");
                } catch (StillRunningTimerException e) {
                    messageBean.setPrompt(e.getMessage());
                    messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                    send(messageBean);
                }
            }
        }
    }

    /**
     * Delete a ship component from the specified coordinates on the player's ship and places it in the ship discard.
     * @param inputCommand an InputCommand object containing the attributes of the command.
     */
    protected void DeleteComponentCommand(InputCommand inputCommand) {
        int x;
        int y;
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        ShipDiscart shipDiscart = ship.getShipdiscart();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            y = yConverter(yExt);

            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent component = getPlayer().getShip().getComponentAt(coordinates);
            component.setIsSoldered(false);
            shipComponent = ship.removeComponentAt(coordinates);
            shipDiscart.addComponent(shipComponent);
            messageBean.setPlayer(getPlayer());
            sendMessage("You removed the component, now has been placed in your ship discard");
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            sendErrorMessage("Invalid input");
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            sendErrorMessage(e.getMessage());
        }
    }

    /**
     * Activates the ship's cannons based on the provided command attributes.
     * The method interprets coordinates given in the input command, converts
     * them to the server's representation, and triggers the cannon activation
     * at the specified coordinates.
     * @param inputCommand the InputCommand object containing attributes
     */
    protected void activateCannonCommand(InputCommand inputCommand) {
        try{
            //0
            int xCannonExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int xCannon = xConverter(xCannonExt);

            //1
            int yCannonExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int yCannon = yConverter(yCannonExt);

            //2
            int xBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int xBattery = xConverter(xBatteryExt);

            //3
            int yBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
            int yBattery = yConverter(yBatteryExt);

            getPlayer().getShip().activateCannon(new Coordinates(xCannon, yCannon), new Coordinates(xBattery, yBattery));

            messageBean.setPlayer(getPlayer());
            sendMessage("You activated the Cannons at " + xCannonExt + " and " + yCannonExt);
        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        } catch(NumberFormatException | IndexOutOfBoundsException e){}
        sendErrorMessage("Invalid attributes");
    }

    /**
     * Sends an error message with the specified prompt and assigns it a BAD_REQUEST status code.
     * The message is prepared using the provided prompt, and then dispatched to the game controller.
     * This message is sent synchronously in direct response to a player's message, providing
     * immediate feedback about an error condition.
     * @param prompt the error message or prompt to be sent to the player
     */
    protected void sendErrorMessage(String prompt){
        messageBean.setPrompt(prompt);
        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
        send(messageBean);
    }

    /**
     * Sends a success message with the specified prompt and assigns it an OK status code.
     * The message is prepared using the provided prompt, and then dispatched to the game controller.
     * This message is sent synchronously in direct response to a player's message, providing
     * immediate feedback about the successful processing of their request.
     * @param prompt the success message or prompt to be sent to the player
     */
    protected void sendMessage(String prompt) {
        messageBean.setPrompt(prompt);
        messageBean.setStatusCode(StatusCode.OK);
        send(messageBean);
    }

    /**
     * Sends an asynchronous message by setting the specified prompt on the message bean
     * and dispatching it for processing.
     * @param prompt the text of the prompt to be included in the asynchronous message
     */
    protected void sendAsynchronousMessage(String prompt) {
        messageBean.setPrompt(prompt);
        send(messageBean);
    }

    /**
     * Generates an asynchronous message by creating a new instance of {@code MessageBean}.
     * The newly created {@code MessageBean} is initialized with the nickname of the player
     * retrieved from the associated player finite state machine.This method does not set
     * any id on the message bean because the message is asynchronous.
     */
    protected void generateAsynchronousMessage() {
        this.messageBean = new MessageBean(playerFiniteStateMachine.getPlayer().getNickname());
    }

    /**
     * Handles the player's turn in the game by transitioning the player's state to {@code WAIT}
     * and delegating the turn handling responsibility to the game controller.
     * This method first transitions the player's finite state machine to a "waiting" state,
     * ensuring the player is in the appropriate state for further processing.
     * It then invokes the game controller to process the game's turn logic.
     */
    protected void handleTurn(){
        playerFiniteStateMachine.transition(PlayerStateName.WAIT);
        gameController.handleTurn();
    }

    /**
     * Given the x coordinate given by the player(4-based), it converts it server internal representation
     * @param x the x-coordinate (input representation) to be transformed
     * @return the x coordinate used in this server(0-based)
     */
    protected int xConverter(int x){
        return x-X_OFFSET;
    }

    /**
     * Converts the given x-coordinate from the server's internal representation
     * back to the player's input representation.
     * @param x the x-coordinate (server representation) to be transformed
     * @return the x-coordinate in the player's input representation (4-based)
     */
    protected int xConverterReverse(int x){
        return x+X_OFFSET;
    }

    /**
     * Converts the y-coordinate from the player's input representation to the server's internal
     * representation.
     * @param y the y-coordinate (input representation) to be transformed
     * @return the converted y-coordinate in the server's internal representation
     */
    protected int yConverter(int y){
        return y-Y_OFFSET;
    }

    /**
     * Converts the given y-coordinate from the server's internal representation
     * back to the player's input representation.
     * @param y the y-coordinate (server representation) to be transformed
     * @return the y-coordinate in the player's input representation
     */
    protected int yConverterReverse(int y){
        return y+Y_OFFSET;
    }

}
