package it.polimi.ingsw.controller.playerController.playerstate.bulding;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.BusyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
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
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private EmptyHandState state;

    @BeforeEach
    void setup() throws Exception {
        player = TestUtils.createPlayer("Player1");
        game = TestUtils.createGameWithOnePlayer(player, RocketColor.RED);
        TestUtils.populateCoveredPoolFromJson(game);

        Ship testShip = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player.setShip(testShip);

        controller = TestUtils.createFakeGameController(game);
        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        state = new EmptyHandState(game, fsm, PlayerStateName.EMPTY_HAND);
    }

    /**
     * Test for a draw covered Card
     * Test transition to Busy Hand
     */
    @Test
    void drawCoveredCard_setsCardAndGoesToBusyHand(){
        InputCommand command = TestUtils.createInputCommand(CommandName.DC, "");
        state.acceptMessage(command);

        assertNotNull(player.getPlayerHand().getCurrentTile(), "Expected a card in hand after drawing");
        assertEquals(PlayerStateName.BUSY_HAND, fsm.getCurrentState().getStateName());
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
        //da rifare
    }

    /**
     * Test for rotation a Component
     */
    @Test
    void rotateComponent_validRotation_appliesRotation(){}

    /**
     * Test for rotation a Component, but the angle is invalid
     */
    @Test
    void rotateComponent_invalidAngle_showsError(){}

    /**
     * Test for peeking at a pile of the Deck on the flight board
     */
    @Test
    void peekDeck_validFirstDeck_transitionsToBusyHand(){}

    /**
     * Test for peeking at a pile of the Deck while is already
     * taken, shows an Error
     */
    @Test
    void peekDeck_whileDeckTaken_showsError(){}

    /**
     * Test for peeking at a pile of the Deck on the flight board
     * But there isnt any placed component
     */
    @Test
    void peekDeck_withoutAnyPlacedComponent_showsError(){}

    /**
     * Test for place a booked component
     */
    @Test
    void placeBookedComponent_validPlacement_setsTile(){}

    /**
     * Test is the timer elapses during the game
     * Transition to PlacingRocket
     */
    @Test
    void timerCallBack_lastSlot_transitionsToPlacingRocket(){}

    /**
     * Test is the timer elapses during the game
     * send Elapsed Message
     */
    @Test
    void timerCallBack_notLastSlot_sendsElapsedMessage(){}

    /**
     * Test if a Player is offline automatically removes Components
     */
    @Test
    void automaticAction_offlinePlayer_removesComponentsAndLoses(){}


}
