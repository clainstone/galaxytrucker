package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscard;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Represents the state of a player when they are holding
 * a ship component or a deck of adventure cards during the ship-building phase.
 * In this state, the player can choose to place the held component on their ship,
 * book the component for later use (if it's a ship component and not a deck),
 * or leave/discard the component/deck.
 */
public class BusyHandState extends PlayerState {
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
    public BusyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

    }

    /**
     * Handles the placement of a ship component at specified coordinates provided as attributes
     * in the input command. If the player currently holds a component, it attempts to place it
     * at the coordinates contained in the command attributes (x, y). When successful, the component
     * is placed at the specified location, and the player's hand is updated. If the player does not
     * hold a tile, or if the input command contains invalid coordinates, appropriate error messages
     * are sent to the player.
     *
     * @param inputCommand the input command containing the coordinates (as attributes) where the
     *                     component should be placed. The first two attributes in the list should
     *                     represent the X and Y coordinates respectively.
     */
    private void PlaceComponentAtCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {
            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            Optional<ShipComponent> heldTile = getPlayer().getPlayerHand().getCurrentTile();
            if (heldTile.isPresent()) {

                //Sets the component at the given position
                game.getShipByPlayer(getPlayer()).setComponentAt(new Coordinates(x, y), heldTile.get());

                //Resets the hand of the player
                getPlayer().getPlayerHand().setCurrentTile(null);
                getPlayer().setLastPlacedComponent(heldTile.get());
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.SET_TILE, xExt, yExt), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            } else {
                game.setPlayer(memento);
                sendErrorMessage("You don't have a tile in your hand", false);
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("invalid attribute", false);
        } catch (BusyException | InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }

    }

    /**
     * Handles the booking of a ship component by the player. If the player is holding a component
     * and the ship discard area is not full, the component is added to the ship discard area and
     * the player's hand is updated to reflect the absence of the held component. If the player is
     * not holding a component or the discard area is full, an appropriate error message is sent.
     *
     * @param inputCommand the input command provided by the player for booking a component.
     */
    private void BookComponentCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        ShipDiscard shipDiscard = getPlayer().getShip().getShipDiscart();
        Optional<ShipComponent> heldTile = getPlayer().getPlayerHand().getCurrentTile();
        if (!shipDiscard.isFull()) {
            if (heldTile.isPresent()) {
                shipDiscard.addComponent(heldTile.get());

                //Once that a tile has been booked it can be put back in the heap of uncovered components
                heldTile.get().setCanBePutBack(false);
                getPlayer().getPlayerHand().setCurrentTile(null);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.BOOK_COMPONENT), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            } else {
                game.setPlayer(memento);
                sendErrorMessage("You don't have a tile in your hand", false);
            }
        } else {
            game.setPlayer(memento);
            sendErrorMessage("You can't book a tile now", false);
        }
    }

    /**
     * Handles the action of leaving a ship component that the player is currently holding.
     * If the held component is valid and can be returned, it is removed from the player's hand
     * and placed back into the component pool(uncovered).
     * If the player is not holding a component, or if the held component cannot be returned,
     * appropriate error messages are sent to the player.
     *
     * @param inputCommand the input command object that triggers the action of leaving a component.
     */
    private void LeaveComponentCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        FlightBoard mementoBoard = game.getFlightBoard().clone();
        Optional<ShipComponent> heldTile = getPlayer().getPlayerHand().getCurrentTile();
        if (heldTile.isPresent() && heldTile.get().canBePutBack()) {
            ShipComponent leftTile = heldTile.get();
            getPlayer().getPlayerHand().setCurrentTile(null);
            game.getFlightBoard().addUncoveredTile(leftTile);
            messageBean.setPlayer(getPlayer());
            messageBean.setLeftComponent(leftTile);
            registerEvent(LogUtils.get(EventType.LEAVE_COMPONENT), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
        } else if (heldTile.isEmpty()) {
            game.setPlayer(mementoPlayer);
            game.setFlightBoard(mementoBoard);
            sendErrorMessage("You don't have a tile in your hand", false);
        } else {
            game.setPlayer(mementoPlayer);
            game.setFlightBoard(mementoBoard);
            sendErrorMessage("You can't put back this tile because has been booked before", false);
        }
    }

    /**
     * Executes the command to discard or leave the deck currently held by the player.
     * If the player is holding a deck, this method checks which specific deck slot the
     * player occupies (first, second, or third) and clears the corresponding holder.
     * It then updates the {@code gameContextBean} and notifies the player of the action.
     * If the player is not holding any deck, an error message is sent.
     *
     * @param inputCommand the input command
     */
    private void DiscardDeckCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        GameContextBean mementoGameContextBean = game.getGameContextBean().clone();


        Optional<SmallDeck> heldDeck = getPlayer().getPlayerHand().getWatchedSmallDeck();
        GameContextBean gameContextBean = game.getGameContextBean();


        //If the player is effectively holding a deck
        if (heldDeck.isPresent()) {

            //If the player is holding the first deck
            if (gameContextBean.getFirstDeckHolder() != null && gameContextBean.getFirstDeckHolder().equals(getPlayer().getNickname())) {
                getPlayer().getPlayerHand().setWatchedSmallDeck(null);
                gameContextBean.setFirstDeckHolder(null);
                messageBean.setGameContextBean(gameContextBean);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.DISCARD_DECK, "first"), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);

            }
            //If the player is holding the second deck
            else if (gameContextBean.getSecondDeckHolder() != null && gameContextBean.getSecondDeckHolder().equals(getPlayer().getNickname())) {
                getPlayer().getPlayerHand().setWatchedSmallDeck(null);
                gameContextBean.setSecondDeckHolder(null);
                messageBean.setGameContextBean(gameContextBean);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.DISCARD_DECK, "second"), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            }
            //If the player is holding the third deck
            else if (gameContextBean.getThirdDeckHolder() != null && gameContextBean.getThirdDeckHolder().equals(getPlayer().getNickname())) {
                getPlayer().getPlayerHand().setWatchedSmallDeck(null);
                gameContextBean.setThirdDeckHolder(null);
                messageBean.setGameContextBean(gameContextBean);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.DISCARD_DECK, "third"), messageBean);
                sendMessage(null, true);
                playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            } else {
                logger.error("Illegal behavior");
            }
        } else {
            game.setPlayer(mementoPlayer);
            game.setGameContextBean(mementoGameContextBean);
            sendErrorMessage("You don't have a deck in your hand", false);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initilizes command already available in every other states plus the set component {@link CommandName#SET}, the remove tile command {@link CommandName#RM}
     * and the place rocket command {@link CommandName#PR}
     * with {@link #initializeCommands()}
     * <p>
     * if the game is not trial then more commands will be available such as {@link CommandName#BOOK}, {@link CommandName#STOP} and {@link CommandName#DP}
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.SET, "<x> <y>", "place tile"), this::PlaceComponentAtCommand);

        initializeCommand(new CommandDefinition(CommandName.RM, "", "leave this tile"), this::LeaveComponentCommand);


        initializeCommand(new CommandDefinition(CommandName.PR, "<index>", "place rocket"), this::PlaceRocketCommand);

        //Level two actions----------------------------------------------

        if (!game.getIsTrial()) {
            initializeCommand(new CommandDefinition(CommandName.BOOK, "", "book this tile"), this::BookComponentCommand);
            initializeCommand(new CommandDefinition(CommandName.TIMER, "", "start the timer"), this::StartNewTimerCommand);
            initializeCommand(new CommandDefinition(CommandName.DP, "", "discard the pile in your hand"), this::DiscardDeckCommand);
        }
    }

    /**
     * Handles the timer expiration event in the BusyHand state.
     */
    @Override
    public void timerCallBack() {
        generateAsynchronousMessage();
        GameContextBean gameContextBean = game.getGameContextBean();
        Optional<ShipComponent> heldTile = getPlayer().getPlayerHand().getCurrentTile();
        Optional<SmallDeck> heldDeck = getPlayer().getPlayerHand().getWatchedSmallDeck();


        if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
            //If the player is holding a tile, he puts it back in his ship discard area.
            if (heldTile.isPresent()) {
                getPlayer().getShip().getShipDiscart().addComponent(heldTile.get());
                getPlayer().getPlayerHand().setCurrentTile(null);
            }

            //If the player is holding a deck, he puts it back on the flight board.
            if (heldDeck.isPresent()) {
                getPlayer().getPlayerHand().setWatchedSmallDeck(null);
            }
            gameContextBean.setFirstDeckHolder(null);
            gameContextBean.setSecondDeckHolder(null);
            gameContextBean.setThirdDeckHolder(null);
            messageBean.setGameContextBean(gameContextBean);
            messageBean.setPlayer(getPlayer());

            //Registers the event and sends an ack message
            registerEvent(LogUtils.get(EventType.TIMER_ELAPSED_LAST_SLOT), messageBean);
            sendMessage(null, true);
            playerFiniteStateMachine.transition(PlayerStateName.PLACING_ROCKET);
        } else {
            registerEvent(LogUtils.get(EventType.TIMER_ELAPSED), messageBean);
            sendMessage(null, false);
        }

    }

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


}

