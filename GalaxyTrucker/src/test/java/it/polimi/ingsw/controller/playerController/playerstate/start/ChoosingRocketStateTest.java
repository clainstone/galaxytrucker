package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.LoadType;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;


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

    /**
     * Tests that a valid rocket color is correctly assigned to the player
     * and that the corresponding starter cabin is added to the center of the ship.
     */
    @Test
    void chooseRocketCommand_validColor_assignsCabinCorrectly() throws Exception {
        InputCommand command = TestUtils.createInputCommand(CommandName.CHOOSE, "RED");
        state.chooseRocketCommand(command);

        assertEquals(RocketColor.RED, player.getRocketColor());
        ShipComponent center = player.getShip().getComponentAt(new Coordinates(3, 2));
        assertNotNull(center);
        assertEquals(LoadType.HUMAN, center.getLoadType());
        assertEquals(RocketColor.RED, ((Cabin) center).getStarterColor());
    }

    /**
     * The selected rocket color has already been taken.
     * The player should not be assigned the color and no changes should be applied.
     */
    @Test
    void chooseRocketCommand_colorAlreadyTaken_showsError() {
        game.getGameContextBean().setRemainingRocketColor(new ArrayList<>(List.of(RocketColor.BLUE)));
        InputCommand command = TestUtils.createInputCommand(CommandName.CHOOSE, "RED");
        state.chooseRocketCommand(command);
        assertNull(player.getRocketColor());
    }

    /**
     * Selected an invalid color.
     * The command should be rejected and the player color should remain null.
     */
    @Test
    void chooseRocketCommand_invalidColorString_showsError() {
        InputCommand command = TestUtils.createInputCommand(CommandName.CHOOSE, "NULL");
        state.chooseRocketCommand(command);
        assertNull(player.getRocketColor());
    }

    /**
     * The command does not include any argument.
     * No rocket color should be assigned to the player.
     */
    @Test
    void chooseRocketCommand_missingArgument_showsError() {
        InputCommand command = TestUtils.createInputCommand(CommandName.CHOOSE, "");
        state.chooseRocketCommand(command);
        assertNull(player.getRocketColor());
    }

    /**
     * Tests automatic behavior for an offline player.
     * The player should be assigned the first available rocket color and a starter cabin.
     */
    @Test
    void automaticAction_assignsFirstAvailableColorAndCabin() throws Exception {
        player.setPlayerIsOnline(false);
        ChoosingRocketState autoState = new ChoosingRocketState(game, fsm, PlayerStateName.CHOOSING_ROCKET);

        assertEquals(RocketColor.RED, player.getRocketColor());
        ShipComponent center = player.getShip().getComponentAt(new Coordinates(3, 2));
        assertNotNull(center);
        assertEquals(RocketColor.RED, ((Cabin) center).getStarterColor());
    }

    /**
     * No rocket colors are available.
     * A RuntimeException should be thrown to indicate that no action can be performed.
     */
    @Test
    void automaticAction_noAvailableColors_throwsException() {
        game.getGameContextBean().getRemainingRocketColor().clear();
        player.setPlayerIsOnline(false);
        assertThrows(RuntimeException.class, () -> new ChoosingRocketState(game, fsm, PlayerStateName.CHOOSING_ROCKET));
    }

    /**
     * Testing the transition state to WAIT
     */
    @Test
    void chooseRocketCommand_validColor_transitionsToPlacingRocket() throws Exception {
        PlayerFiniteStateMachine spyFSM = spy(new PlayerFiniteStateMachine(player, game, gameController));
        ChoosingRocketState state = new ChoosingRocketState(game, spyFSM, PlayerStateName.CHOOSING_ROCKET);

        InputCommand command = TestUtils.createInputCommand(CommandName.CHOOSE, "RED");
        state.chooseRocketCommand(command);

        verify(spyFSM).transition(PlayerStateName.WAIT);
    }

}
