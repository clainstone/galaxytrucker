package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;


public class PlacingRocketStateTest {

    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private PlacingRocketState state;
    private PlacingRocketState state2;

    @BeforeEach
    void setup() throws Exception {
        player = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);
        game = TestUtils.createGame(List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));
        TestUtils.populateCoveredPoolFromJson(game);

        player.setShip(new Ship(false));
        player2.setShip(new Ship(false));
        controller = TestUtils.createFakeGameController(game);
        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        state = new PlacingRocketState(game, fsm, PlayerStateName.PLACING_ROCKET);
        state2 = new PlacingRocketState(game, fsm2, PlayerStateName.PLACING_ROCKET);
    }

    /**
     * Tests that if the player is offline, the state automatically places the rocket
     * in the first available slot (position 1) and transitions to CHECK_SHIP.
     */
    @Test
    void automaticAction_offline() throws Exception {
        FlightBoard boardSpy = spy(game.getFlightBoard());
        game.setFlightBoard(boardSpy);
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));

        new PlacingRocketState(game, fsm2, PlayerStateName.PLACING_ROCKET);
        verify(boardSpy).setStartingPos(player2, 1);
        verify(fsm2).transition(PlayerStateName.CHECK_SHIP);
    }

    /**
     * Tests that a valid numeric input command "PR 2" results in placing the rocket
     * at position 2 and transitioning to CHECK_SHIP.
     */
    @Test
    void placeRocket_validInput() throws Exception {
        FlightBoard boardSpy = spy(game.getFlightBoard());
        game.setFlightBoard(boardSpy);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.PR, "2");
        state.acceptMessage(cmd);
        verify(boardSpy).setStartingPos(player, 2);
        verify(fsm).transition(PlayerStateName.CHECK_SHIP);
    }

    /**
     * Tests that a non‐numeric input does not transition the FSM
     * and does not attempt to place the rocket.
     */
    @Test
    void placeRocket_nonNumericInput() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.PR, "error");
        state.acceptMessage(cmd);
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that if setStartingPos throws AlreadyTakenPositionException for index 3,
     * the FSM does not transition.
     */
    @Test
    void placeRocket_invalidIndexException() throws Exception {
        FlightBoard boardSpy = spy(game.getFlightBoard());
        doThrow(new AlreadyTakenPositionException("taken")).when(boardSpy).setStartingPos(player, 3);
        game.setFlightBoard(boardSpy);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.PR, "3");
        state.acceptMessage(cmd);
        verify(fsm, never()).transition(any());
    }

    /**
     * Tests that if setStartingPos throws AlreadyTakenPositionException for index 1,
     * the FSM does not transition (same as the previous test but for position 1).
     */
    @Test
    void placeRocket_alreadyTakenPosition() throws Exception {
        FlightBoard boardSpy = spy(game.getFlightBoard());
        doThrow(new AlreadyTakenPositionException("taken")).when(boardSpy).setStartingPos(player, 1);
        game.setFlightBoard(boardSpy);

        InputCommand cmd = TestUtils.createInputCommand(CommandName.PR, "1");
        state.acceptMessage(cmd);
        verify(fsm, never()).transition(any());
    }
}
