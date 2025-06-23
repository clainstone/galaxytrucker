package it.polimi.ingsw.controller.playerController.playerState.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.start.ChoosingRocketState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.LoadType;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class ChoosingRocketStateTest {

    private Player player;
    private Game game;
    private GameController gameController;
    private PlayerFiniteStateMachine fsm;
    private ChoosingRocketState state;

    @BeforeEach
    void setup() throws Exception {
        player = TestUtils.createPlayer("Player1");
        game = TestUtils.createGameWithOnePlayer(player, RocketColor.RED);
        gameController = TestUtils.createFakeGameController(game);
        fsm = new PlayerFiniteStateMachine(player, game, gameController);
        state = new ChoosingRocketState(game, fsm, PlayerStateName.CHOOSING_ROCKET);
    }

    @Test
    void chooseRocketCommand_validColor_assignsCabinCorrectly() throws Exception {
        InputCommand command = TestUtils.createInputCommand(CommandName.CH, "RED");
        state.chooseRocketCommand(command);

        assertEquals(RocketColor.RED, player.getRocketColor());
        ShipComponent center = player.getShip().getComponentAt(new Coordinates(3, 3));
        assertNotNull(center);
        assertEquals(LoadType.HUMAN, center.getLoadType());
        assertEquals(RocketColor.RED, ((Cabin) center).getStarterColor());
    }

}
