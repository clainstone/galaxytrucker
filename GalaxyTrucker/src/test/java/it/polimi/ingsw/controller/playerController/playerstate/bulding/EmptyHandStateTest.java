package it.polimi.ingsw.controller.playerController.playerstate.bulding;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.BusyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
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
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class EmptyHandStateTest {

    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private EmptyHandState state;
    private EmptyHandState state2;

    @BeforeEach
    void setup() throws Exception {
        player = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);
        game = TestUtils.createGame( List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));
        TestUtils.populateCoveredPoolFromJson(game);

        Ship testShip = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player.setShip(testShip);
        player2.setShip(TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json"));

        controller = TestUtils.createFakeGameController(game);
        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        fsm.setCurrentState(new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        fsm2.setCurrentState(new EmptyHandState(game, fsm2, PlayerStateName.EMPTY_HAND));
        state = new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND);
        state2 = new EmptyHandState(game, fsm2, PlayerStateName.EMPTY_HAND);
    }

    /**
     * Test for a draw covered Card
     * Test transition to Busy Hand
     */
    @Test
    void drawCoveredCard_setsCardAndGoesToBusyHand(){
        InputCommand command = TestUtils.createInputCommand(CommandName.DC, "");
        state.acceptMessage(command);

        assertNotNull(player.getPlayerHand().getCurrentTile());
        verify(fsm).transition(PlayerStateName.BUSY_HAND);
    }

    /**
     * Test for a draw uncovered Card
     */
    @Test
    void drawUncoveredCard_validId_setsCardAndGoesToBusyHand(){
        List<ShipComponent> uncovered = game.getFlightBoard().getComponentPool().getUncoveredTiles();
        assertFalse(uncovered.isEmpty());

        ShipComponent chosen = uncovered.getFirst();
        InputCommand command = TestUtils.createInputCommand(CommandName.DU, chosen.getId());
        state.acceptMessage(command);

        assertEquals(chosen.getName(), player.getPlayerHand().getCurrentTile().get().getName());
        assertEquals(PlayerStateName.BUSY_HAND, fsm.getCurrentState().getStateName());
    }

    /**
     * Test for a draw covered Card in an emptyPool
     * Must show an Error
     */
    @Test
    void drawCoveredCard_emptyPool_showsErrorAndNoTransition(){
        game.getFlightBoard().getComponentPool().getCoveredTiles().clear();

        InputCommand command = TestUtils.createInputCommand(CommandName.DC, "");
        state.acceptMessage(command);

        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        verify(fsm, never()).transition(any());
    }

    /**
     *  Test for remove a Component
     */
    @Test
    void removeComponent_movesToHandAndTransitions() throws Exception {
        Coordinates coord = new Coordinates(3, 1);
        assertNotNull(player.getShip().getComponentAt(coord));
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        InputCommand remove = TestUtils.createInputCommand(CommandName.RM, "7 6");
        state.acceptMessage(remove);

        assertTrue(player.getPlayerHand().getCurrentTile().isPresent()); //Presente in mano
        assertEquals(coord, player.getPlayerHand().getCurrentTile().get().getCoordinates()); //Coordinate del componente
        assertThrows(EmptyCoordinatesException.class, () -> player.getShip().getComponentAt(coord)); //Non presente sulla nave
        assertEquals(PlayerStateName.BUSY_HAND, fsm.getCurrentState().getStateName()); //Stato successivo
    }

    /**
     * Test for rotation a Component
     */
    @Test
    void rotateComponent_validRotation_appliesRotation() throws Exception {
        Coordinates coord = new Coordinates(3, 1);
        assertNotNull(player.getShip().getComponentAt(coord));

        InputCommand rotate = TestUtils.createInputCommand(CommandName.RT, "7 6 90");
        state.acceptMessage(rotate);

        assertNotNull(player.getShip().getComponentAt(coord));
        verify(fsm, never()).transition(any());
    }

    /**
     * Test for rotation a Component, but the angle is invalid
     */
    @Test
    void rotateComponent_invalidAngle_showsError() throws Exception {
        Coordinates coord = new Coordinates(3, 1);
        assertNotNull(player.getShip().getComponentAt(coord));

        ShipComponent before = player.getShip().getComponentAt(coord);
        InputCommand rotate = TestUtils.createInputCommand(CommandName.RT, "7 6 45");
        state.acceptMessage(rotate);
        ShipComponent after = player.getShip().getComponentAt(coord);

        assertNotNull(after);
        assertEquals(before.getNorth().getType(), after.getNorth().getType());
        assertEquals(before.getEast().getType(),  after.getEast().getType());
        assertEquals(before.getSouth().getType(), after.getSouth().getType());
        assertEquals(before.getWest().getType(),  after.getWest().getType());

        verify(fsm, never()).transition(any());
    }

    /**
     * Test for peeking at a pile of the Deck on the flight board
     */
    @Test
    void peekDeck_validFirstDeck_transitionsToBusyHand(){
        assertFalse(game.getFlightBoard().getFirstDeck().isEmpty()); //ci sono i deck
        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isEmpty());

        InputCommand peek = TestUtils.createInputCommand(CommandName.PP, "1");
        state.acceptMessage(peek);

        assertTrue(player.getPlayerHand().getWatchedSmallDeck().isPresent());
        assertEquals(PlayerStateName.BUSY_HAND, fsm.getCurrentState().getStateName());
    }

    /**
     * Test for peeking at a pile of the Deck while is already
     * taken, shows an Error
     */
    @Test
    void peekDeck_whileDeckTaken_showsError(){
        InputCommand firstPeek = TestUtils.createInputCommand(CommandName.PP, "1");
        state.acceptMessage(firstPeek);
        assertEquals(PlayerStateName.BUSY_HAND, fsm.getCurrentState().getStateName());

        fsm.setCurrentState(new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND));
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        InputCommand secondPeek = TestUtils.createInputCommand(CommandName.PP, "1");
        state.acceptMessage(secondPeek);
        assertEquals(PlayerStateName.EMPTY_HAND, fsm.getCurrentState().getStateName());

        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
    }

    /**
     * Test for peeking at a pile of the Deck on the flight board
     * But there isn't any placed component
     */
    @Test
    void peekDeck_withoutAnyPlacedComponent_showsError(){
        player.setShip(new Ship(false));
        assertEquals(0, player.getShip().getNumOfComponents());

        fsm.setCurrentState(new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND));
        InputCommand peek = TestUtils.createInputCommand(CommandName.PP, "1");
        state.acceptMessage(peek);
        assertEquals(PlayerStateName.EMPTY_HAND, fsm.getCurrentState().getStateName());

        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
    }

    /**
     * Test for place a booked component
     */
    @Test
    void placeBookedComponent_validPlacement_setsTile() throws Exception {
        Coordinates coord = new Coordinates(2, 3);
        ShipComponent toBook = player.getShip().removeComponentAt(coord);
        assertNotNull(toBook);
        ShipDiscard discard = player.getShip().getShipDiscart();
        discard.addComponent(toBook);
        assertTrue(discard.getComponents().contains(toBook));

        fsm.setCurrentState(new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND));
        String PBC = "1 " + (coord.getX() + 4) + " " + (coord.getY() + 5);
        InputCommand place = TestUtils.createInputCommand(CommandName.PBC, PBC);
        state.acceptMessage(place);

        Optional<ShipComponent> placed = Optional.ofNullable(player.getShip().getComponentAt(coord));
        assertTrue(placed.isPresent());
        assertSame(toBook, placed.get());

        assertEquals(PlayerStateName.EMPTY_HAND, fsm.getCurrentState().getStateName());
    }

    /**
     * Test is the timer is in the last Slot
     * Transition to PlacingRocket
     */
    @Test
    void timerCallBack_lastSlot_transitionsToPlacingRocket(){
        int max = game.getFlightBoard().getTimerMaxSlots();
        game.getGameContextBean().setCurrentTimerPosition(max);
        state.timerCallBack();

        assertEquals(PlayerStateName.PLACING_ROCKET, fsm.getCurrentState().getStateName());
    }

    /**
     * Test is the timer isn't in the last Slot
     * send Elapsed Message
     */
    @Test
    void timerCallBack_notLastSlot_sendsElapsedMessage(){
        int notLast = game.getFlightBoard().getTimerMaxSlots() - 1;
        game.getGameContextBean().setCurrentTimerPosition(notLast);
        fsm.setCurrentState(new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND));
        state.timerCallBack();

        assertEquals(PlayerStateName.EMPTY_HAND, fsm.getCurrentState().getStateName());
    }

    /**
     * Test if a Player is offline automatically removes Components
     */
    @Test
    void automaticAction_offlinePlayer_removesComponentsAndLoses() throws Exception {
        player.setPlayerIsOnline(false);
        assertTrue(player2.getShip().getShipDiscart().getComponents().size() > 0);
        assertTrue(player2.hasLost());
        assertEquals(PlayerStateName.WAIT, fsm2.getCurrentState().getStateName());
    }

}
