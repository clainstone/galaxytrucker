package it.polimi.ingsw.controller.playerController.playerstate.bulding;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.BusyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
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

import java.util.List;
import java.util.Optional;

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

        state  = new BusyHandState(game,  fsm,  PlayerStateName.BUSY_HAND);
        state2 = new BusyHandState(game, fsm2, PlayerStateName.BUSY_HAND);
    }

    @Test
    void placeComponent_valid_setsComponentAndTransitions() throws Exception {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player.getPlayerHand().setCurrentTile(comp);

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "4", "5");
        state.acceptMessage(command);

        Coordinates coord = new Coordinates(0, 0);
        assertSame(comp, game.getShipByPlayer(player).getComponentAt(coord));
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());
        verify(fsm).transition(PlayerStateName.EMPTY_HAND);
    }

    @Test
    void placeComponent_noTileInHand_errorAndNoTransition() {
        assertTrue(player.getPlayerHand().getCurrentTile().isEmpty());

        InputCommand command = TestUtils.createInputCommand(CommandName.SET, "4", "5");
        state.acceptMessage(command);
        verify(fsm, never()).transition(any());

        Coordinates coord = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, ()-> game.getShipByPlayer(player).getComponentAt(coord));
    }

    @Test
    void placeComponent_invalidAttributes_errorAndNoTransition(){}

    @Test
    void placeComponent_busyException_errorAndNoTransition(){}

    @Test
    void placeComponent_invalidIndexException_errorAndNoTransition(){}

    @Test
    void leaveComponent_tilePresent_addsToBoardAndTransitions(){}

    @Test
    void leaveComponent_noTileInHand_errorAndNoTransition(){}

    @Test
    void leaveComponent_tileNotReturnable_errorAndNoTransition(){}

    @Test
    void bookComponent_valid_addsToDiscardAndTransitions(){}

    @Test
    void bookComponent_noTileInHand_errorAndNoTransition(){}

    @Test
    void bookComponent_discardFull_errorAndNoTransition(){}

    @Test
    void discardDeck_firstHolder_removesDeckAndTransitions(){}

    @Test
    void discardDeck_secondHolder_removesDeckAndTransitions(){}

    @Test
    void discardDeck_thirdHolder_removesDeckAndTransitions(){}

    @Test
    void discardDeck_noDeckInHand_errorAndNoTransition(){}

    @Test
    void placeRocket_validInput_setsPositionAndTransitions(){}

    @Test
    void placeRocket_nonNumericInput_errorAndNoTransition(){}

    @Test
    void placeRocket_positionAlreadyTaken_errorAndNoTransition(){}


    @Test
    void startTimer_atMaxSlot_errorAndNoTransition(){}

    @Test
    void startTimer_valid_startsTimerAndSendsMessage(){}

    @Test
    void startTimer_timerAlreadyRunning_errorAndNoTransition(){}


    @Test
    void timerCallback_lastSlot_withTileInHand_transfersToDiscardAndTransitionsToPlacingRocket(){}

    @Test
    void timerCallback_lastSlot_withDeckInHand_reinsertsDeckAndTransitionsToPlacingRocket(){}

    @Test
    void timerCallback_midSlot_sendsElapsedMessageAndNoTransition(){}

    @Test
    void automaticAction_offlinePlayer_clearsComponentsSetsLostAndTransitionsToWait(){}

}
