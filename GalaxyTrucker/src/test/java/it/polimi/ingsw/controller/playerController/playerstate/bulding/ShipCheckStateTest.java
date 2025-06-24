package it.polimi.ingsw.controller.playerController.playerstate.bulding;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.PlacingRocketState;
import it.polimi.ingsw.controller.playerController.playerstate.building.ShipCheckState;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShipCheckStateTest {
    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private ShipCheckState state;
    private ShipCheckState state2;

    @BeforeEach
    void setup() throws Exception {
        player  = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);

        game = TestUtils.createGame(List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));

        Ship valid = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player.setShip(valid);
        player2.setShip(TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json"));
        controller = TestUtils.createFakeGameController(game);

        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        state = new ShipCheckState(game, fsm, PlayerStateName.CHECK_SHIP);
        state2 = new ShipCheckState(game, fsm2, PlayerStateName.CHECK_SHIP);
        fsm.setCurrentState(state);
        fsm2.setCurrentState(state2);
    }


    @Test
    void acceptMessage_CheckAndTransitions() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.CS, "");
        state.acceptMessage(cmd);

        verify(fsm).transition(PlayerStateName.POPULATING_SHIP);
    }
}
