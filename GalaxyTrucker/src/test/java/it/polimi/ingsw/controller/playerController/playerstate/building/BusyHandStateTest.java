package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscard;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BusyHandStateTest {

    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private BusyHandState state;
    private BusyHandState state2;

    @BeforeEach
    void setUp() throws Exception {
        player = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);

        game = TestUtils.createGame(List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));
        TestUtils.populateCoveredPoolFromJson(game);

        Ship testShip = TestUtils.loadShipFromJson("shipGrid/test_ship/test_grid.json");
        player.setShip(testShip);
        player2.setShip(TestUtils.loadShipFromJson("shipGrid/test_ship/test_grid.json"));


        controller = TestUtils.createFakeGameController(game);
        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        fsm.setCurrentState(new BusyHandState(game, fsm, PlayerStateName.BUSY_HAND));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        fsm2.setCurrentState(new BusyHandState(game, fsm2, PlayerStateName.BUSY_HAND));

        state = new BusyHandState(game, fsm, PlayerStateName.BUSY_HAND);
        state2 = new BusyHandState(game, fsm2, PlayerStateName.BUSY_HAND);
    }

    /**
     * Tests that placing a valid component moves it from the player's hand to the ship grid
     * and transitions the FSM to EMPTY_HAND.
     */
    @Test
    void placeComponent_valid() throws Exception {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "4", "5");
        state.acceptMessage(command);

        Coordinates coord = new Coordinates(0, 0);
        assertSame(comp, game.getShipByPlayer(player).getComponentAt(coord));
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that attempting to place without a tile in hand produces an error
     * and does not change state or place a component.
     */
    @Test
    void placeComponent_noTileInHand() {
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "4", "5");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        Coordinates coord = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, () -> game.getShipByPlayer(player).getComponentAt(coord));
    }

    /**
     * Tests that invalid SET command arguments are handled gracefully:
     * the component remains in hand and no state transition occurs.
     */
    @Test
    void placeComponent_invalidAttributes() {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "Xerror", "Yerror");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent());
        assertSame(comp, player.getPlayerHand().getCurrentTile().get());
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that placing on an occupied coordinate throws BusyException,
     * keeps the tile in hand, and does not transition state.
     */
    @Test
    void placeComponent_busyException() throws Exception {
        Coordinates busyCoord = new Coordinates(2, 1);
        ShipComponent originalComp = game.getShipByPlayer(player).getComponentAt(busyCoord);
        assertNotNull(originalComp);

        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "6", "6");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent());
        assertSame(comp, player.getPlayerHand().getCurrentTile().get());
        assertSame(originalComp, game.getShipByPlayer(player).getComponentAt(busyCoord));
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that placing outside grid bounds throws InvalidIndexException,
     * keeps the tile in hand, and does not transition state.
     */
    @Test
    void placeComponent_invalidIndexException() throws Exception {
        Coordinates busyCoord = new Coordinates(2, 1);
        ShipComponent originalComp = game.getShipByPlayer(player).getComponentAt(busyCoord);
        assertNotNull(originalComp);

        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "-10", "-10");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent());
        assertSame(comp, player.getPlayerHand().getCurrentTile().get());
        assertSame(originalComp, game.getShipByPlayer(player).getComponentAt(busyCoord));
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that removing a component from hand (RM) returns it to the flight board pool
     * and transitions to EMPTY_HAND.
     */
    @Test
    void leaveComponent_tilePresent() {
        ShipComponent comp = TestUtils.createShipComponent(1);
        player.getPlayerHand().setCurrentTile(comp);

        int before = game.getFlightBoard().getComponentPool().getUncoveredTiles().size();
        InputCommand command = TestUtils.createInputCommand(CommandName.RM, "");
        state.acceptMessage(command);
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        assertEquals(before + 1, game.getFlightBoard().getComponentPool().getUncoveredTiles().size());
        assertTrue(game.getFlightBoard().getComponentPool().getUncoveredTiles().contains(comp));
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that RM with no tile in hand produces an error and no transition,
     * leaving the flight board pool unchanged.
     */
    @Test
    void leaveComponent_noTileInHand() throws Exception {
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        int beforeUncovered = game.getFlightBoard().getComponentPool().getUncoveredTiles().size();

        InputCommand command = TestUtils.createInputCommand(CommandName.RM, "");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        assertEquals(beforeUncovered, game.getFlightBoard().getComponentPool().getUncoveredTiles().size());
    }

    /**
     * Tests that RM when the component cannot be put back produces an error and no transition,
     * and the tile remains in hand.
     */
    @Test
    void leaveComponent() throws Exception {
        ShipComponent comp = TestUtils.createShipComponent(0);
        comp.setCanBePutBack(false);
        player.getPlayerHand().setCurrentTile(comp);
        int beforeUncovered = game.getFlightBoard().getComponentPool().getUncoveredTiles().size();

        InputCommand command = TestUtils.createInputCommand(CommandName.RM, "");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent());
        assertSame(comp, player.getPlayerHand().getCurrentTile().get());
        assertEquals(beforeUncovered, game.getFlightBoard().getComponentPool().getUncoveredTiles().size());
    }

    /**
     * Tests that BOOK adds the tile in hand to the ship discard and transitions to EMPTY_HAND.
     */
    @Test
    void bookComponent_valid() throws Exception {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);
        ShipDiscard discard = player.getShip().getShipDiscart();
        int beforeSize = discard.getComponents().size();
        assertFalse(discard.isFull());

        InputCommand command = TestUtils.createInputCommand(CommandName.BOOK, "");
        state.acceptMessage(command);

        assertEquals(beforeSize + 1, discard.getComponents().size());
        assertTrue(discard.getComponents().contains(comp));
        assertFalse(comp.canBePutBack());
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that BOOK with no tile in hand produces an error and no transition,
     * leaving the discard unchanged.
     */
    @Test
    void bookComponent_noTileInHand() {
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        ShipDiscard discard = player.getShip().getShipDiscart();
        int beforeSize = discard.getComponents().size();

        InputCommand command = TestUtils.createInputCommand(CommandName.BOOK, "");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        assertEquals(beforeSize, discard.getComponents().size());
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
    }

    /**
     * Tests that BOOK when discard is full produces an error and no transition,
     * leaving tile in hand and discard unchanged.
     */
    @Test
    void bookComponent_discardFull() throws Exception {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        ShipDiscard originalDiscard = player.getShip().getShipDiscart();
        ShipDiscard spyDiscard = spy(originalDiscard);
        doReturn(true).when(spyDiscard).isFull();

        Ship originalShip = player.getShip();
        Ship spyShip = spy(originalShip);
        when(spyShip.getShipDiscart()).thenReturn(spyDiscard);
        player.setShip(spyShip);
        int beforeSize = spyDiscard.getComponents().size();

        InputCommand command = TestUtils.createInputCommand(CommandName.BOOK, "");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent());
        assertSame(comp, player.getPlayerHand().getCurrentTile().get());
        assertEquals(beforeSize, spyDiscard.getComponents().size());
    }

    /**
     * Tests that DP removes the watched small deck from hand if held by the player,
     * clears its holder in GameContextBean, and transitions to EMPTY_HAND.
     */
    @Test
    void discardDeck_firstHolder() {
        SmallDeck firstDeck = game.getFlightBoard().getFirstDeck();
        player.getPlayerHand().setWatchedSmallDeck(firstDeck);
        game.getGameContextBean().setFirstDeckHolder(player.getNickname());

        InputCommand command = TestUtils.createInputCommand(CommandName.DP, "");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isEmpty());
        assertNull(game.getGameContextBean().getFirstDeckHolder());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that DP for second deck holder behaves similarly.
     */
    @Test
    void discardDeck_secondHolder() {
        SmallDeck secondDeck = game.getFlightBoard().getSecondDeck();
        player.getPlayerHand().setWatchedSmallDeck(secondDeck);
        game.getGameContextBean().setSecondDeckHolder(player.getNickname());

        InputCommand command = TestUtils.createInputCommand(CommandName.DP, "");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isEmpty());
        assertNull(game.getGameContextBean().getSecondDeckHolder());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that DP for third deck holder behaves similarly.
     */
    @Test
    void discardDeck_thirdHolder() {
        SmallDeck thirdDeck = game.getFlightBoard().getThirdDeck();
        player.getPlayerHand().setWatchedSmallDeck(thirdDeck);
        game.getGameContextBean().setThirdDeckHolder(player.getNickname());

        InputCommand command = TestUtils.createInputCommand(CommandName.DP, "");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isEmpty());
        assertNull(game.getGameContextBean().getThirdDeckHolder());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    /**
     * Tests that DP with no deck in hand produces an error and no transition.
     */
    @Test
    void discardDeck_noDeckInHand_errorAndNoTransition() {
        player.getPlayerHand().setWatchedSmallDeck(null);
        game.getGameContextBean().setFirstDeckHolder(null);
        game.getGameContextBean().setSecondDeckHolder(null);
        game.getGameContextBean().setThirdDeckHolder(null);

        InputCommand command = TestUtils.createInputCommand(CommandName.DP, "");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        assertNull(game.getGameContextBean().getFirstDeckHolder());
        assertNull(game.getGameContextBean().getSecondDeckHolder());
        assertNull(game.getGameContextBean().getThirdDeckHolder());
    }

    /**
     * Tests that a valid place-rocket (PR) command calls FlightBoard.setStartingPos(...)
     * and transitions the FSM to CHECK_SHIP.
     */
    @Test
    void placeRocket_validInput() throws Exception {
        FlightBoard board = spy(game.getFlightBoard());
        game.setFlightBoard(board);

        InputCommand command = TestUtils.createInputCommand(CommandName.PR, "1");
        state.acceptMessage(command);
        verify(board).setStartingPos(player, 1);
        verify(fsm).transition(PlayerStateName.CHECK_SHIP);
    }

    /**
     * Tests that a non‐numeric place-rocket argument is rejected,
     * with no transition.
     */
    @Test
    void placeRocket_nonNumericInput() {
        InputCommand command = TestUtils.createInputCommand(CommandName.PR, "error");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that if the chosen rocket position is already taken,
     * setStartingPos throws AlreadyTakenPositionException, and
     * no state transition occurs.
     */
    @Test
    void placeRocket_positionAlreadyTaken() throws Exception {
        FlightBoard board = spy(game.getFlightBoard());
        doThrow(new AlreadyTakenPositionException("taken")).when(board).setStartingPos(player, 1);
        game.setFlightBoard(board);

        InputCommand command = TestUtils.createInputCommand(CommandName.PR, "1");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());
    }


    /**
     * Tests that STOP at the maximum timer slot does nothing:
     * no transition, and timer position remains unchanged.
     */
    /*
    @Test
    void startTimer_atMaxSlot(){
        int maxSlot = game.getFlightBoard().getTimerMaxSlots();
        game.getGameContextBean().setCurrentTimerPosition(maxSlot);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.STOP, "");
        state.acceptMessage(cmd);
        verify(fsm, never()).transition(any());

        assertEquals(maxSlot, game.getGameContextBean().getCurrentTimerPosition());
    }

     */

    /**
     * Tests that TIMER at a valid slot starts the timer exactly once,
     * increments timerPosition, and does not transition state.
     */
    /*
    @Test
    void startTimer_valid() throws Exception {
        int initialSlot = game.getFlightBoard().getTimerMaxSlots() - 1;
        game.getGameContextBean().setCurrentTimerPosition(initialSlot);

        CustomTimer timerMock = mock(CustomTimer.class);
        GameController spyController = spy(controller);
        doReturn(timerMock).when(spyController).getBuildingTimer();

        fsm = spy(new PlayerFiniteStateMachine(player, game, spyController));
        state = new BusyHandState(game, fsm, PlayerStateName.BUSY_HAND);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.TIMER, "");
        state.acceptMessage(cmd);

        verify(timerMock, times(1)).start();
        assertEquals(initialSlot + 1, game.getGameContextBean().getCurrentTimerPosition());
        verify(fsm, never()).transition(any());
    }

     */

    /**
     * Tests that if the timer is already running (StillRunningTimerException),
     * the exception is caught, no transition happens, and timerPosition stays the same.
     */
    /*
    @Test
    void startTimer_timerAlreadyRunning() throws Exception {
        int initialSlot = game.getFlightBoard().getTimerMaxSlots() - 1;
        game.getGameContextBean().setCurrentTimerPosition(initialSlot);

        CustomTimer timerMock = mock(CustomTimer.class);
        doThrow(new StillRunningTimerException("timer still running")).when(timerMock).start();
        GameController spyController = spy(controller);
        doReturn(timerMock).when(spyController).getBuildingTimer();

        fsm = spy(new PlayerFiniteStateMachine(player, game, spyController));
        state = new BusyHandState(game, fsm, PlayerStateName.BUSY_HAND);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.START, "");
        state.acceptMessage(cmd);
        verify(fsm, never()).transition(any());

        assertEquals(initialSlot, game.getGameContextBean().getCurrentTimerPosition());;
    }

     */

    /**
     * Tests timer callback on last slot when a tile is in hand:
     * the tile moves to ShipDiscard, hand is cleared, all deck holders reset,
     * and FSM transitions to PLACING_ROCKET.
     */
    /*
    @Test
    void timerCallback_lastSlot_withTileInHand(){
        int maxSlot = game.getFlightBoard().getTimerMaxSlots();
        game.getGameContextBean().setCurrentTimerPosition(maxSlot);
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        ShipDiscard discard = player.getShip().getShipDiscart();
        state.timerCallBack();
        assertTrue(discard.getComponents().contains(comp));
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        GameContextBean ctx = game.getGameContextBean();
        assertNull(ctx.getFirstDeckHolder());
        assertNull(ctx.getSecondDeckHolder());
        assertNull(ctx.getThirdDeckHolder());
        verify(fsm).transition(PlayerStateName.PLACING_ROCKET);
    }

     */

    /**
     * Tests timer callback on last slot when a deck is in hand:
     * the deck is returned to FlightBoard, holder reset,
     * and FSM transitions to PLACING_ROCKET.
     */
    /*
    @Test
    void timerCallback_lastSlot_withDeckInHand(){
        int maxSlot = game.getFlightBoard().getTimerMaxSlots();
        game.getGameContextBean().setCurrentTimerPosition(maxSlot);

        SmallDeck deck = game.getFlightBoard().getFirstDeck();
        player.getPlayerHand().setWatchedSmallDeck(deck);
        game.getGameContextBean().setFirstDeckHolder(player.getNickname());
        state.timerCallBack();

        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isEmpty());
        assertNull(game.getGameContextBean().getFirstDeckHolder());
        verify(fsm).transition(PlayerStateName.PLACING_ROCKET);
    }

     */

    /**
     * Tests timer callback during mid-slot (not last):
     * only an elapsed message is sent, no state transition.
     */
    /*
    @Test
    void timerCallback_midSlot(){
        int mid = game.getFlightBoard().getTimerMaxSlots() - 1;
        game.getGameContextBean().setCurrentTimerPosition(mid);
        state.timerCallBack();
        verify(fsm, never()).transition(any());
    }

     */

    /**
     * Tests automaticAction for an offline player:
     * ship components are discarded, player is marked lost,
     * and FSM moves to WAIT.
     */
    @Test
    void automaticAction_offlinePlayer() {
        player.setPlayerIsOnline(false);
        assertTrue(player2.getShip().getShipDiscart().getComponents().size() > 0);
        assertTrue(player2.hasLost());
        assertEquals(PlayerStateName.WAIT, fsm2.getCurrentState().getStateName());
    }
}