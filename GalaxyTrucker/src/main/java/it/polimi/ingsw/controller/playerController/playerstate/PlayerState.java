package it.polimi.ingsw.controller.playerController.playerstate;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.CommandRegistry;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.AssemblyErrorType;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscard;
import it.polimi.ingsw.model.Ship.ShipError;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents the abstract base class for various player states in the game. It manages
 * the transition logic, command initialization, and communication between the
 * player and the game controller. Every concrete state represents a state where a player can be during the game, and
 * defines a list of commands that a player can execute. This class contains some command(function) that can be used
 * by various concrete states. If a command(function) is used only used in the concrete state, it's declared in that
 * state as a private method, otherwise it's declared in this class as a protected method.
 *
 * @author Alessandro Palliccia
 * @author Daniele Panza
 */
public abstract class PlayerState {
    /**
     * This indicates the offset between coordinates used in this application logic and coordinates used in the
     * original game (so the input that the player sends). In the application logic all coordinates are 0-based, either x
     * or y; this is not true in the original game where x are 4-based and y are 5-based, so a conversion is needed.
     */
    private static final int X_OFFSET = 4;
    private static final int Y_OFFSET = 5;
    protected static Logger logger = LogManager.getLogger(PlayerState.class);
    private final HashMap<CommandName, Command> commandByName;
    private final CommandRegistry commandRegistry;
    protected Game game;
    protected PlayerStateName playerStateName;
    protected PlayerFiniteStateMachine playerFiniteStateMachine;
    protected GameController gameController;
    protected MessageBean messageBean;

/*================================CONSTRUCTORS AREA==================================*/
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
        messageBean = new MessageBean(getPlayer().getNickname());
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Processes an input command sent by a player. If the command exists in the command map,
     * it is executed. Otherwise, an invalid command message is sent to the player.
     * Every concrete state defines a set of executable commands, so the response of this function
     * can vary depending on the concrete state class.
     *
     * @param message the InputCommand object containing the command and its associated details.
     */
    public void acceptMessage(InputCommand message) {

        //Initialize the messageBean to send to the player
        this.messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
        this.messageBean.setMessageId(message.getMessageId());

        if (commandByName.containsKey(message.getCommand())) {

            //Gets the command from the command map
            Command command = commandByName.get(message.getCommand());

            //executes the command
            synchronized (gameController.getGame()) {
                command.execute(message);
            }
        } else {

            //Notify the player that the command is not valid for that player state
            sendErrorMessage("Can't execute this command now", false);
            logger.debug("Player :" + playerFiniteStateMachine.getPlayer().getNickname() + "inserted an invalid command :" + message.getCommand());
        }
    }

    /**
     * Represents the standard callback that is executed every time that the timer ends. Every state can override this
     * method to define its particular behaviour
     */
    public void timerCallBack() {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
        messageBean.setPrompt("Timer has elapsed");
        send(messageBean);
    }

/*================================GETTERS AREA==================================*/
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
     * Needed for testing
     */
    public PlayerStateName getStateName() {
        return playerStateName;
    }

//*================================SETTERS AREA==================================*/
    /**
     * Sets the player state name for the specified message bean.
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

/*================================NOT PUBBLIC METHODS AREA==================================*/
    /**
     * Initializes the command map and registers commands specific to the current state.
     * This method is called during the setup of the player's state and is expected to define
     * and configure all necessary commands associated with this state.
     * The implementation is let to the concrete state.
     */
    protected void initializeCommands() {
        commandByName.put(CommandName.DIS, this::disconnectionCommand);
        commandByName.put(CommandName.RECONN, this::reconnectionCommand);
        initializeCommand(new CommandDefinition(CommandName.QUIT, "", "early lands"), this::earlyLandingCommand);
    }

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
     *
     * @param messageBean the MessageBean instance to be sent to the player as a delta
     */
    protected void updatePlayerField(MessageBean messageBean) {
        messageBean.setPlayer(getPlayer());
    }

    /**
     * Executes the automatic action associated with the current player state.
     * This abstract method is intended to define the behavior of the action to perform
     * when a player crashes
     */
    protected abstract void automaticAction();

    /**
     * Removes destroyed components from the ship and processes the impact of a shot.
     * This method updates the ship's state by removing the specific component at hit coordinates
     * and any other disconnected components.
     *
     * @param direction      the direction of the incoming shot
     * @param shotCoordinate the coordinate value of the shot
     * @param hitCoordinate  the coordinates on the ship where the shot landed
     * @param type           the type of shot or action that caused the destruction
     * @throws InvalidIndexException      if the coordinates referred to an invalid position
     * @throws EmptyCoordinatesException  if the hit coordinates are empty or undefined
     * @throws SolderedComponentException if the operation involves a soldered component
     */
    protected void removeDestroyedComponents(Direction direction, int shotCoordinate, Coordinates hitCoordinate, String type) throws InvalidIndexException, EmptyCoordinatesException, SolderedComponentException {
        ShipComponent shipComponent = getPlayer().getShip().getComponentAt(hitCoordinate);
        shipComponent.setIsSoldered(false);

        //Removes the component at the impact coordinates
        getPlayer().getShip().removeComponentAt(hitCoordinate);
        getPlayer().getShip().getShipDiscart().addComponent(shipComponent);
        registerEvent(LogUtils.get(EventType.DESTROYED_COMPONENT, xConverterReverse(hitCoordinate.getX()), yConverterReverse(hitCoordinate.getY()),
                type, direction), messageBean);

        //Removes every tile not connected to any other
        ArrayList<ShipComponent> tilesRemoved = getPlayer().getShip().removeSingleComponents();
        for (ShipComponent tile : tilesRemoved) {
            Coordinates newCoordinates = tile.getCoordinates();
            registerEvent(LogUtils.get(EventType.DESTROYED_COMPONENT, xConverterReverse(newCoordinates.getX()), yConverterReverse(newCoordinates.getY()),
                    type, direction), messageBean);
            getPlayer().getShip().getShipDiscart().addComponent(tile);
        }
        messageBean.setPlayer(getPlayer());
    }

    /**
     * Starts a new timer within the current game context. The method manages the state
     * of the timer, ensures that it cannot be started beyond its maximum allowed position,
     * and handles exceptions if the timer is already running.
     *
     * @param inputCommand the input command received from a client, encapsulating
     *                     relevant information such as the sender and attributes for the command
     */
    protected void StartNewTimerCommandAfterRocketPlacing(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();
        GameContextBean mementoBean = gameContextBean.clone();

        if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
            sendErrorMessage("The timer is on its maximum position, you can't start it again", false);
        } else {
            try {

                //Starts a new timer
                gameController.getBuildingTimer().start();

                //Notify the client to start his local timer
                messageBean.setTriggerTimer(true);

                //Increases the slot of the timer
                int oldValue = gameContextBean.getCurrentTimerPosition();
                gameContextBean.setCurrentTimerPosition(oldValue + 1);

                messageBean.setGameContextBean(gameContextBean);

                //Sets in order to show the prompt to all players in the game.
                messageBean.setPromptForAll(true);
                int nextPos = oldValue;
                nextPos++;

                registerEvent(LogUtils.get(EventType.TIMER_START, nextPos), messageBean);
                sendMessage(null, false);
            } catch (StillRunningTimerException e) {
                game.setGameContextBean(mementoBean);
                sendErrorMessage(e.getMessage(), false);
            }
        }

    }

    protected void StartNewTimerCommand(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();
        if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots() - 1) {
            sendErrorMessage("You can't start the last timer if you haven't placed your rocket", false);
        } else {
            StartNewTimerCommandAfterRocketPlacing(inputCommand);
        }
    }

    /**
     * Executes the early landing command for the player. This method marks the player as having lost
     *
     * @param inputCommand the input command triggering the early landing logic
     */
    protected void earlyLandingCommand(InputCommand inputCommand) {
        getPlayer().setHasLost(true);

        messageBean.setPlayer(getPlayer());
        registerEvent(LogUtils.get(EventType.EARLY_LANDING), messageBean);
        sendMessage(null, false);
    }

    /**
     * Handles the disconnection of a player from the game.
     * It updates the player's online status, decreases the count of connected players,
     * and sends appropriate notifications to the disconnecting player and all other players.
     * If only one player remains connected after the disconnection, it starts a timer
     * for ending the game. Finally, it triggers the {@code automaticAction} defined
     * by the player's current state
     *
     * @param inputCommand The input command indicating the disconnection.
     */
    protected void disconnectionCommand(InputCommand inputCommand) {
        if (getPlayer().getPlayerIsOnline()) {
            getPlayer().setPlayerIsOnline(false);
            gameController.decreaseNumOfConnectedPlayers();

            //Notify the network that this player should be disconnected
            //This message is seen only by one player
            messageBean.setDisconnect(true);
            messageBean.setReceiver(getPlayer().getNickname());

            //Explicitly set the receiver of the message.
            sendMessage("You have been disconnected", false);

            //This message will be seen by all players in the game
            generateAsynchronousMessage();
            messageBean.setPromptForAll(true);

            registerEvent(LogUtils.get(EventType.DISCONNECTION), messageBean);
            sendAsynchronousMessage("Player " + getPlayer().getNickname() + " has been disconnected");

            //If the game has no enough players to continue, stop it and start the timer
            if (gameController.getNumOfConnectedPlayers() == 1) {
                try {
                    //If this timer expires, then the game will end.
                    gameController.getGameEndTimer().start();
                } catch (StillRunningTimerException e) {
                    logger.error("This timer should not be started twice");
                }
            }
            //Performs the automatic action associated with this concrete state.
            automaticAction();
        } else {
            logger.debug("Player " + getPlayer().getNickname() + " can't disconnect two times in a row");
        }
    }

    /**
     * Handles the reconnection of a previously disconnected player to the game.
     * If successful, updates the player's online status and increases the count of connected players.
     * When the second player reconnects, stops the game end timer and sends them an updated game and some
     * info about the player's current state.
     *
     * @param inputCommand The input command triggering the reconnection action
     */
    protected void reconnectionCommand(InputCommand inputCommand) {
        if (!getPlayer().getPlayerIsOnline()) {

            getPlayer().setPlayerIsOnline(true);
            gameController.increaseNumOfConnectedPlayers();

            //This means that before this reconnection there was only one player active, so the endGame timer was running
            if (gameController.getNumOfConnectedPlayers() == 2) {
                try {
                    gameController.getGameEndTimer().stop();


                } catch (ExpiredTimerException e) {
                    logger.debug("The game end timer has already expired, so the game is terminating", e);
                }
            }
            //Registers the event and sends the message to the client
            MessageBean newMessageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECONNECTION), newMessageBean);
            send(newMessageBean);

            //Now the player should receive a new copy of all the game model, and some info about
            // his last state in the game.
            sendEventRegistry();
            sendAllGameModel();
            prepareContext();

        } else {
            logger.debug("Player " + getPlayer().getNickname() + " can't reconnect two times in a row");
        }
    }

    /**
     * Delete a ship component from the specified coordinates on the player's ship and places it in the ship discard.
     *
     * @param inputCommand an InputCommand object containing the attributes of the command.
     */
    protected void DeleteComponentCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        int x;
        int y;
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        ShipDiscard shipDiscard = ship.getShipDiscart();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            y = yConverter(yExt);

            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent component = getPlayer().getShip().getComponentAt(coordinates);

            //Unsolder the component in order to be removed safely
            component.setIsSoldered(false);

            shipComponent = ship.removeComponentAt(coordinates);
            shipDiscard.addComponent(shipComponent);
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVE_COMPONENT, xExt, yExt), messageBean);
            sendMessage(null, false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid input", false);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Activates the ship's cannons based on the provided command attributes.
     * The method interprets coordinates given in the input command, converts
     * them to the server's representation, and triggers the cannon activation
     * at the specified coordinates.
     *
     * @param inputCommand the InputCommand object containing attributes
     */
    protected void activateCannonCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {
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
            registerEvent(LogUtils.get(EventType.ACTIVATE_CANNON, xCannonExt, yCannonExt, xBatteryExt, yBatteryExt), messageBean);
            sendMessage(null, false);
        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        }

    }

    /**
     * Executes the action of placing a rocket at a specified position on the flight board.
     *
     * @param inputCommand the input command containing attributes for executing the placement action.
     */
    protected void PlaceRocketCommand(InputCommand inputCommand) {
        FlightBoard memento = game.getFlightBoard().clone();

        try {
            int position = Integer.parseInt(inputCommand.getAttributesList().get(0));

            game.getFlightBoard().setStartingPos(getPlayer(), position);
            messageBean.setFlightBoard(game.getFlightBoard());
            registerEvent(LogUtils.get(EventType.PLACE_ROCKET, position), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.CHECK_SHIP);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setFlightBoard(memento);
            sendErrorMessage("Invalid input", false);
        } catch (InvalidIndexException | AlreadyTakenPositionException e) {
            game.setFlightBoard(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Executes the command to check the validity of the current player's ship.
     * If there are any errors, an error message explaining what was built wrong (and how) is then sent to the player.
     *
     * @param inputCommand the input command that triggered the ship check action
     * @author Alessandro Palliccia
     * @author Daniele Panza
     */
    protected void CheckShipCommand(InputCommand inputCommand) {

        //Check the ship
        game.getShipByPlayer(getPlayer()).checkShip();
        messageBean.setPlayer(getPlayer());

        //If the ship is ok, go to the next state to populate the ship
        if (game.getShipByPlayer(getPlayer()).isErrorListEmpty()) {
            sendMessage("Ship check successful", true);
            playerFiniteStateMachine.transition(PlayerStateName.POPULATING_SHIP);
        } else {
            StringBuilder errorsExplained = new StringBuilder();
            ArrayList<ShipError> errorsList = game.getShipByPlayer(getPlayer()).getErrorList();

            errorsExplained.append("Ship check failed, there are some errors:").append("\n");

            for (ShipError error : errorsList) {
                Coordinates errorCoordinates = error.getCoordinates();
                AssemblyErrorType errorType = error.getAssemblyErrorType();

                if (errorType != AssemblyErrorType.SHIP_FRAGMENTED) {
                    errorsExplained.append("Component at ");
                    errorsExplained.append(xConverterReverse(errorCoordinates.getX()));
                    errorsExplained.append(" ");
                    errorsExplained.append(yConverterReverse(errorCoordinates.getY()));
                    errorsExplained.append(" position");
                }

                switch (errorType) {
                    case CONNECTOR_MISMATCH:
                        errorsExplained.append(" has a connector with a mismatch to another adjacent one.");
                        break;
                    case SMOOTH_ADJACENT_CONNECTOR:
                        errorsExplained.append(" has a connector which is next to a smooth side.");
                        break;
                    case ENGINE_BLOCKED:
                        errorsExplained.append(" has its engine head blocked by another component.");
                        break;
                    case ENGINE_WRONG_DIRECTION:
                        errorsExplained.append(" has its engine head not pointing to the back of the ship.");
                        break;
                    case CANNON_BLOCKED:
                        errorsExplained.append(" has its cannon head blocked by another component.");
                        break;
                    case OUT_OF_BOUNDS:
                        errorsExplained.append(" is placed outside of the allowed building area.");
                        break;
                    case SHIP_FRAGMENTED:
                        errorsExplained.append("There is a fragment of the ship disconnected from the rest.");
                        break;
                }

                errorsExplained.append("\n");
            }

            sendErrorMessage(errorsExplained.toString(), true);
            playerFiniteStateMachine.transition(PlayerStateName.BUILDING_SHIP_FIX);
        }
    }

    /**
     * Sends an error message with the specified prompt and assigns it a BAD_REQUEST status code.
     * The message is prepared using the provided prompt, and then dispatched to the game controller.
     * If the cached flag is true, the message is cached, and sent to the player with the next player state change.
     * If the flag is false, the message is sent synchronously in direct response to a player's message, providing
     * immediate feedback about an error condition.
     *
     * @param prompt the error message or prompt to be sent to the player
     * @param cached indicates whether the message should be cached or sent immediately
     */
    protected void sendErrorMessage(String prompt, boolean cached) {
        messageBean.setPrompt(prompt);
        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
        if (cached) {
            playerFiniteStateMachine.setCachedMessageBean(messageBean);
        } else {
            send(messageBean);
        }
    }

    /**
     * Sends a message based on the provided prompt and assigns it an OK status code.
     * The message is prepared using the provided prompt, and then dispatched to the game controller.
     * If the cached flag is true, the message is cached, and sent to the player with the next player state change.
     * If the flag is false, the message is sent instantly in direct response to a player's message, providing
     * immediate feedback about a correct result.
     *
     * @param prompt The message prompt to be sent.
     * @param cached indicates whether the message should be cached or sent immediately
     */
    protected void sendMessage(String prompt, boolean cached) {
        messageBean.setPrompt(prompt);
        messageBean.setStatusCode(StatusCode.OK);
        if (cached) {
            playerFiniteStateMachine.setCachedMessageBean(messageBean);
        } else {
            send(messageBean);
        }
    }

    /**
     * Sends an asynchronous message by setting the specified prompt on the message bean
     * and dispatching it for processing.
     *
     * @param prompt the text of the prompt to be included in the asynchronous message
     */
    protected void sendAsynchronousMessage(String prompt) {
        messageBean.setPrompt(prompt);
        send(messageBean);
    }

    /**
     * Generates an asynchronous message by creating a new instance of {@code MessageBean}, and saving
     * it in the {@code messageBean} field.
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
     * This method first transitions the player's finite state machine to a "waiting" state in order to block
     * any spam of command that cannot be executed in series.
     * It then invokes the game controller to process the game's turn logic.
     */
    protected void handleTurn() {

        //Waits for a long period of time.
        longWait();

        playerFiniteStateMachine.transition(PlayerStateName.WAIT);
        gameController.handleTurn();
    }

    /**
     * Given the x coordinate given by the player(4-based), it converts in server internal representation
     *
     * @param x the x-coordinate (input representation) to be transformed
     * @return the x coordinate used in this server(0-based)
     */
    protected int xConverter(int x) {
        return x - X_OFFSET;
    }

    /**
     * Converts the given x-coordinate from the server's internal representation
     * back to the player's input representation.
     *
     * @param x the x-coordinate (server representation) to be transformed
     * @return the x-coordinate in the player's input representation (4-based)
     */
    protected int xConverterReverse(int x) {
        return x + X_OFFSET;
    }

    /**
     * Converts the y-coordinate from the player's input representation to the server's internal
     * representation.
     *
     * @param y the y-coordinate (input representation) to be transformed
     * @return the converted y-coordinate in the server's internal representation
     */
    protected int yConverter(int y) {
        return y - Y_OFFSET;
    }

    /**
     * Converts the given y-coordinate from the server's internal representation
     * back to the player's input representation.
     *
     * @param y the y-coordinate (server representation) to be transformed
     * @return the y-coordinate in the player's input representation
     */
    protected int yConverterReverse(int y) {
        return y + Y_OFFSET;
    }

    /**
     * Registers a player event with the given text and updates the message bean.
     * The event is created and associated with the player of this state and added to the event registry.
     *
     * @param text        The text description of the event
     * @param messageBean The message bean to be updated with the new event
     */
    protected void registerEvent(String text, MessageBean messageBean) {
        Event event = new Event(getPlayer().getNickname(), text);
        messageBean.addEvent(event);
        gameController.addEvent(event);
    }

    /**
     * Suspend this thread for a short period of time as indicated by {@link GameController#getShortDelayTime()}}
     */
    protected void shortWait() {
        if (gameController.isDelayEnabled()) {
            try {
                Thread.sleep(gameController.getShortDelayTime());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Suspend this thread for a long period of time as indicated by {@link GameController#getLongDelayTime()}}
     */
    protected void longWait() {
        if (gameController.isDelayEnabled()) {
            try {
                Thread.sleep(gameController.getLongDelayTime());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * This method creates a new MessageBean instance associated with the player's
     * nickname, initializes state-specific commands, sets the name of the current
     * player state, and assigns the command registry before sending the message.
     * It serves as a utility for handling state transitions and communicating info about
     * current state after a player reconnection
     */
    private void prepareContext() {

        if (playerFiniteStateMachine.getCachedMessageBean() != null) {
            messageBean = playerFiniteStateMachine.getCachedMessageBean();
        } else {
            messageBean = new MessageBean(playerFiniteStateMachine.getPlayer().getNickname());
        }
        initializeCommands();
        setStateName(messageBean);
        setCommandRegistry(messageBean);
        updatePlayerField(messageBean);
        if (playerFiniteStateMachine.getCachedMessageBean() != null) {
            playerFiniteStateMachine.setCachedMessageBean(null);
        }
        send(messageBean);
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
     * Creates a new messageBean attaching to it a copy of all the game model, and sends it to the player.
     */
    private void sendAllGameModel() {
        MessageBean newMessageBean = new MessageBean(getPlayer().getNickname());
        newMessageBean.setGame(game);
        send(newMessageBean);
    }

    /**
     * Sends the event registry of the current game session.
     */
    private void sendEventRegistry() {
        EventRegistry eventRegistry = gameController.getEventRegistry();
        MessageBean newMessageBean = new MessageBean(getPlayer().getNickname());
        newMessageBean.setEventRegistryAndClone(eventRegistry);
        send(newMessageBean);
    }

}
