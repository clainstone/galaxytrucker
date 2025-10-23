package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscard;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.RotateDirection;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.utils.ShipDAO;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * Represents the state of a player when his hand is empty
 * during the ship-building phase. In this state, the player can perform actions such
 * as drawing new ship components (either covered or uncovered), placing their rocket to
 * signify completion of their ship, or interacting with their partially built ship by
 * removing or rotating components.
 */
public class EmptyHandState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     *                                 to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     */
    public EmptyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Executes the logic for drawing a covered card from the component pool.
     * The method updates the player's state and sends appropriate messages based
     * on the outcome of the action. If the component pool is empty, an exception
     * is handled to notify the player.
     *
     * @param inputCommand the input command containing the parameters for executing the draw action
     */
    private void DrawCoveredCardCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        FlightBoard mementoBoard = game.getFlightBoard().clone();

        Player player = getPlayer();
        try {
            ShipComponent shipComponent = game.getFlightBoard().uncoverCoveredComponent();
            //Solders the last placed component
            player.solderLastPlacedComponent();
            player.getPlayerHand().setCurrentTile(shipComponent);
            messageBean.setPlayer(player);
            messageBean.setDrawnCoveredTile(shipComponent);
            registerEvent(LogUtils.get(EventType.DRAW_COVERED_CARD, shipComponent.getName().replace("_", " ")), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (EmptyComponentPoolException e) {
            game.setFlightBoard(mementoBoard);
            game.setPlayer(mementoPlayer);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Executes the action for drawing an uncovered card from the component pool.
     * This method retrieves the specified card based on an id provided in the input command,
     * updates the player's hand with the drawn card. The id represents the id of the component
     * If the provided index is invalid or if an error occurs during the process, corresponding error
     * messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes for executing the draw action,
     *                     including the "index" key specifying the position of the component.
     */
    private void DrawUncoveredCardCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        FlightBoard mementoBoard = game.getFlightBoard().clone();

        Player player = getPlayer();
        int id;
        try {

            //Represents the id of the card
            //0(tiles id are 1-based, conversion is not necessary)
            id = Integer.parseInt(inputCommand.getAttributesList().getFirst());

            ShipComponent shipComponent = game.getFlightBoard().removeUncoveredComponent(id);
            PlayerHand playerHand = player.getPlayerHand();
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPlayer(player);
            messageBean.setDrawnUncoveredTile(shipComponent);
            player.solderLastPlacedComponent();
            registerEvent(LogUtils.get(EventType.DRAW_UNCOVERED_CARD, shipComponent.getName().replace("_", " ")), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (IndexOutOfBoundsException | NumberFormatException | InvalidIndexException e) {
            game.setFlightBoard(mementoBoard);
            game.setPlayer(mementoPlayer);
            sendErrorMessage("Invalid attributes", false);
        }
    }

    /**
     * Executes the logic for peeking at a pile of cardsLevelTwo on the flight board.
     * This method determines which deck the player intends to peek at based
     * on the provided input, validates the action, and updates the game state accordingly.
     * If the game state does not allow the action or if invalid parameters are provided,
     * appropriate error messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes for executing the peek action.
     */
    private void PeekPileOfCardsCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        GameContextBean mementoBean = game.getGameContextBean().clone();

        Ship ship = game.getShipByPlayer(getPlayer());
        if (ship.getNumOfComponents() > 1) {
            FlightBoard flightBoard = game.getFlightBoard();
            int whichDeck;
            try {

                //0(this is 1-based), no need to convert to 0-based
                whichDeck = Integer.parseInt(inputCommand.getAttributesList().getFirst());

                GameContextBean gameContextBean = game.getGameContextBean();
                String playerNick = playerFiniteStateMachine.getPlayerName();

                if (whichDeck == 1) {
                    if (gameContextBean.getFirstDeckHolder() == null) {
                        gameContextBean.setFirstDeckHolder(playerNick);
                        getPlayer().solderLastPlacedComponent();
                        SmallDeck smallDeck = flightBoard.getFirstDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
                        playerHand.setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setGameContextBean(gameContextBean);
                        registerEvent(LogUtils.get(EventType.PEEK_PILE, "first"), messageBean);
                        sendMessage(null, true);
                        playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                    } else {
                        game.setPlayer(mementoPlayer);
                        game.setGameContextBean(mementoBean);

                        sendErrorMessage("You can't watch now this deck", false);
                    }
                } else if (whichDeck == 2) {
                    if (gameContextBean.getSecondDeckHolder() == null) {
                        gameContextBean.setSecondDeckHolder(playerNick);
                        getPlayer().solderLastPlacedComponent();
                        SmallDeck smallDeck = flightBoard.getSecondDeck();
                        getPlayer().getPlayerHand().setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setGameContextBean(gameContextBean);
                        registerEvent(LogUtils.get(EventType.PEEK_PILE, "second"), messageBean);
                        sendMessage(null, true);
                        playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                    } else {

                        game.setPlayer(mementoPlayer);
                        game.setGameContextBean(mementoBean);
                        sendErrorMessage("You can't watch now this deck", false);
                    }
                } else if (whichDeck == 3) {
                    if (gameContextBean.getThirdDeckHolder() == null) {
                        gameContextBean.setThirdDeckHolder(playerNick);
                        getPlayer().solderLastPlacedComponent();
                        SmallDeck smallDeck = flightBoard.getThirdDeck();
                        getPlayer().getPlayerHand().setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setGameContextBean(gameContextBean);
                        registerEvent(LogUtils.get(EventType.PEEK_PILE, "third"), messageBean);
                        sendMessage(null, true);
                        playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                    } else {

                        game.setPlayer(mementoPlayer);
                        game.setGameContextBean(mementoBean);
                        sendErrorMessage("You can't watch now this deck", false);
                    }
                } else if (whichDeck == 4) {
                    game.setPlayer(mementoPlayer);
                    game.setGameContextBean(mementoBean);
                    sendErrorMessage("You can't watch the fourth deck, is not permitted", false);
                } else {
                    game.setPlayer(mementoPlayer);
                    game.setGameContextBean(mementoBean);
                    sendErrorMessage("Invalid deck number", false);
                }

            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                game.setPlayer(mementoPlayer);
                game.setGameContextBean(mementoBean);
                sendErrorMessage("Invalid attributes", false);
            }

        } else {
            game.setPlayer(mementoPlayer);
            game.setGameContextBean(mementoBean);
            sendErrorMessage("You cant hold a deck, you didn't place any component on your ship", false);
        }
    }

    /**
     * Executes the action of placing a booked ship component at a specified position on the player's ship.
     * The method removes the specified component from the player's discard pile (ShipDiscard) and places
     * it at the given coordinates on the player's ship. If the input is invalid or the operation fails,
     * appropriate error messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes
     */
    private void PlaceBookedComponentCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();

        int id;
        int x;
        int y;
        ShipDiscard shipDiscard = game.getShipByPlayer(getPlayer()).getShipDiscart();
        Ship ship = getPlayer().getShip();
        try {

            //0, this is indicating the id of the component
            id = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            x = xConverter(xExt);

            //2
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            y = yConverter(yExt);

            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent component = shipDiscard.removeComponent(Integer.toString(id));
            ship.setComponentAt(coordinates, component);
            getPlayer().setLastPlacedComponent(component);
            messageBean.setPlayer(getPlayer());

            registerEvent(LogUtils.get(EventType.SET_TILE, xExt, yExt), messageBean);
            sendMessage(null, false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(mementoPlayer);
            sendErrorMessage("Invalid attributes", false);
        } catch (BusyException | InvalidIndexException e) {
            game.setPlayer(mementoPlayer);
            sendErrorMessage(e.getMessage(), false);
        }

    }

    /**
     * Removes a ship component from the specified coordinates on the player's ship and places it back
     * into the player's hand.
     *
     * @param inputCommand the input command containing attributes for executing the remove action,
     *                     including the "x" and "y" coordinates specifying the component's position
     */
    private void RemoveComponentCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        int x;
        int y;
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        PlayerHand playerHand = getPlayer().getPlayerHand();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            y = yConverter(yExt);

            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVE_COMPONENT, xExt, yExt), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Executes the action of rotating a ship component at a specified position on the player's ship.
     * This method reads the attributes from the provided input command, including the coordinates
     * of the component, the rotation direction, and the angle. It validates the input and performs
     * the rotation operation if valid. Every rotation is executed "in place", so when the component
     * is in the ship but has not been soldered yet.
     *
     * @param inputCommand the input command containing attributes for executing the rotation action,
     *                     including:
     *                     - "x": the x-coordinate of the component to rotate.
     *                     - "y": the y-coordinate of the component to rotate.
     *                     - "angle": the angle of rotation (must be a multiple of 90 and within the range -360 to 360).
     */
    private void RotateComponentCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        Ship ship = getPlayer().getShip();
        int x;
        int y;
        RotateDirection direction;
        int angle;
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            y = yConverter(yExt);

            //2
            angle = Integer.parseInt(inputCommand.getAttributesList().get(2));

            if (angle < 0) {
                angle = angle * (-1);
                direction = RotateDirection.COUNTERCLOCKWISE;
            } else {
                direction = RotateDirection.CLOCKWISE;
            }

            if (angle < -360 || angle > 360 || Math.floorMod(angle, 90) != 0) {
                game.setPlayer(memento);
                sendErrorMessage("Invalid angle", false);
            } else {
                Coordinates coordinates = new Coordinates(x, y);
                ship.rotateComponentAt(coordinates, direction, angle);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.ROTATE_COMPONENT, xExt, yExt, angle), messageBean);
                sendMessage(null, false);
            }
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    private RotateDirection directionParser(String direction) throws IllegalArgumentException {
        if (direction.equals("cw")) return RotateDirection.CLOCKWISE;
        else if (direction.equals("ccw")) return RotateDirection.COUNTERCLOCKWISE;
        else throw new IllegalArgumentException("Invalid direction: " + direction);
    }

    /**
     * Load a serialized ship from the disk
     *
     * @param inputCommand the input command containing details about the name of the file to be loaded
     */
    private void loadShipCommand(InputCommand inputCommand) {
        try {

            //0
            String fileName = inputCommand.getAttributesList().getFirst();


            Ship loadedShip = ShipDAO.getInstance().loadShip(fileName);
            getPlayer().setShip(loadedShip);
            messageBean.setPlayer(getPlayer());
            sendMessage(null, false);
        } catch (NoSuchElementException e) {
            sendErrorMessage("Enter a file name", false);
        } catch (NotFoundException e) {
            sendErrorMessage("File not found", false);
        }
    }

    private void transitionToFixShip(InputCommand inputCommand) {
        playerFiniteStateMachine.transition(PlayerStateName.BUILDING_SHIP_FIX);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes PlayerState's default commands,
     * it also adds the DC command (DrawCoveredCard command), DU command (DrawUncoveredCard command),
     * PR command (PlaceRocket command), RM command (RemoveComponent command) and the RT command (RotateComponent command).
     * <p>
     * if the game's level is 2 it then adds the T command (StartNewTimer command),PP command (PeekPileOfCards command)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.DC, "", "draw a covered tile"), this::DrawCoveredCardCommand);

        initializeCommand(new CommandDefinition(CommandName.DU, "<id>", "draw an uncovered tile"), this::DrawUncoveredCardCommand);

        initializeCommand(new CommandDefinition(CommandName.PR, "<index>", "place your rocket"), this::PlaceRocketCommand);

        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove a tile"), this::RemoveComponentCommand);

        initializeCommand(new CommandDefinition(CommandName.RT, "<x> <y> <angle>(must be multiple of 90, between -360 and 360)", "rotate tile"), this::RotateComponentCommand);

        //Level two actions----------------------------------------------

        if (!game.getIsTrial()) {
            initializeCommand(new CommandDefinition(CommandName.TIMER, "", "start the timer"), this::StartNewTimerCommand);
            initializeCommand(new CommandDefinition(CommandName.PP, "<index>", "peek a pile of cards"), this::PeekPileOfCardsCommand);
            initializeCommand(new CommandDefinition(CommandName.PBC, "<id> <x> <y>", "place a booked tile on the ship"), this::PlaceBookedComponentCommand);
        }

        //-------------Debug section, this will be used during the demo----------------
        if (game.getComponentPool().isCustomModeEnabled()) {
            initializeCommand(new CommandDefinition(CommandName.LOAD, "<file_name>", "load a ship from the disk"), this::loadShipCommand);
            initializeCommand(new CommandDefinition(CommandName.GTF, "", "go to fix ship state"), this::transitionToFixShip);
        }

    }

    //------DEBUG--------

    /**
     * If the player disconnects in this phase loses all his ship component, so he gets defeated.
     * it happens after a long delay, and all of his components are sent to the shipdiscart
     * {@link Ship#removeAndGetAllComponents()},
     * {@link it.polimi.ingsw.model.Ship.ShipDiscard#addComponent(ShipComponent)}
     * <p>
     * then the message is sent via {@link #sendMessage(String, boolean)}
     */

    @Override
    protected void automaticAction() {
        longWait();

        //Retrieves every component from the ship grid
        ArrayList<ShipComponent> allComponents = getPlayer().getShip().removeAndGetAllComponents();

        //Adds every component that was present in the ship grid to the discard area
        for (ShipComponent component : allComponents) {
            getPlayer().getShip().getShipDiscart().addComponent(component);
        }

        getPlayer().setHasLost(true);
        messageBean.setPlayer(getPlayer());

        registerEvent(LogUtils.get(EventType.DISCONNECTED_BUILDING), messageBean);
        sendMessage(null, true);

        handleTurn();
    }

    /**
     * Handles the behavior that occurs when the timer elapses during the game.
     * This method checks the current timer position and determines an appropriate
     * action based on whether the timer has reached the last slot or not.
     */
    @Override
    public void timerCallBack() {
        generateAsynchronousMessage();
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                registerEvent(LogUtils.get(EventType.TIMER_ELAPSED), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.PLACING_ROCKET);
            } else {
                registerEvent(LogUtils.get(EventType.TIMER_ELAPSED), messageBean);
                sendMessage(null, false);
            }
        }
    }
}
