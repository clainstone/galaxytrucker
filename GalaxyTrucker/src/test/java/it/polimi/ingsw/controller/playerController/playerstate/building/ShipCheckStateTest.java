package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

public class ShipCheckStateTest {
    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private ShipCheckState state;

    @BeforeEach
    void setup() throws Exception {
        player = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);

        game = TestUtils.createGameWithOnePlayer(player, RocketColor.RED);
        game.setFlightBoard(new FlightBoard(false, game));

        Ship valid = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player.setShip(valid);
        controller = TestUtils.createFakeGameController(game);

        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        state = new ShipCheckState(game, fsm, PlayerStateName.CHECK_SHIP);
        fsm.setCurrentState(state);
    }

    /**
     * Tests that when the player issues the CHECK command on a valid ship,
     * the FSM transitions to the POPULATING_SHIP state.
     */
    @Test
    void acceptMessage_CheckAndTransitions() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.CHECK, "");
        state.acceptMessage(cmd);
        verify(fsm).transition(PlayerStateName.POPULATING_SHIP);
    }
}
