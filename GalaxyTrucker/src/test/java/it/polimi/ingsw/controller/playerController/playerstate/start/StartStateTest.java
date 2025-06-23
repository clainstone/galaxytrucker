package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class StartStateTest {

    private Game game;
    private Player player;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private StartState state;

    @BeforeEach
    void setup() {
        player = TestUtils.createPlayer("Player1");
        game = TestUtils.createGameWithOnePlayer(player, RocketColor.RED);
        controller = TestUtils.createFakeGameController(game);
        fsm = new PlayerFiniteStateMachine(player, game, controller);
        state = new StartState(game, fsm, PlayerStateName.START);
    }

    /**
     * Tests that the first player who says "start" triggers the game start,
     * sets the flag in the context, and proceeds with the turn.
     */
    @Test
    void startGameCommand_firstPlayer_setsFlagAndProceeds() {
        InputCommand command = TestUtils.createInputCommand(CommandName.S, "");
        state.acceptMessage(command);
        assertTrue(game.getGameContextBean().getSomeoneSaidStart());
    }

    /**
     * If someone already started the game, the command should return an error and do nothing.
     */
    @Test
    void startGameCommand_alreadyStarted_showsError() {
        game.getGameContextBean().setSomeoneSaidStart(true);
        InputCommand command = TestUtils.createInputCommand(CommandName.S, "");
        state.acceptMessage(command);
        assertTrue(game.getGameContextBean().getSomeoneSaidStart());
    }

    /**
     * Testing the transition state to WAIT
     */
    @Test
    void startGameCommand_valid_transitionsToWaitState() {
        PlayerFiniteStateMachine spyFSM = spy(new PlayerFiniteStateMachine(player, game, controller));
        StartState spyState = new StartState(game, spyFSM, PlayerStateName.START);

        InputCommand command = TestUtils.createInputCommand(CommandName.S, "");
        spyState.acceptMessage(command);
        verify(spyFSM, atLeastOnce()).transition(PlayerStateName.WAIT);
    }
}
