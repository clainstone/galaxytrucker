package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ChoosingRocketTurnHandlerTest {

    private GameController controller;
    private TurnHandlerContainer turnHandlerContainer;
    private Game game;
    private ChoosingRocketTurnHandler turnHandler;
    private Player p1, p2;

    @BeforeEach
    void setup() {
        p1 = TestUtils.createPlayer("Player1");
        p2 = TestUtils.createPlayer("Player2");

        game = TestUtils.createGame(
                List.of(p1, p2),
                List.of(RocketColor.RED, RocketColor.BLUE)
        );

        controller = mock(GameController.class);
        when(controller.getGame()).thenReturn(game);
        turnHandlerContainer = mock(TurnHandlerContainer.class);

        PlayerFiniteStateMachine fsm1 = mock(PlayerFiniteStateMachine.class);
        PlayerFiniteStateMachine fsm2 = mock(PlayerFiniteStateMachine.class);
        when(controller.getPlayerFiniteStateMachine(p1)).thenReturn(fsm1);
        when(controller.getPlayerFiniteStateMachine(p2)).thenReturn(fsm2);

        turnHandler = new ChoosingRocketTurnHandler(controller, turnHandlerContainer);
    }

    /**
     * Verify the transition to start and the new turnHandler is of type BuildingTurnHandler
     */
    @Test
    void handleChoosingRocketPhase_transitionToStartWhenAllPlayersHandled() {
        turnHandler.start();
        turnHandler.handle();   // Primo player ha finito, nessuna transizione
        turnHandler.handle();   // Secondo player ha finito, transizione a START
        turnHandler.handle();   // cambio turnHandler

        verify(controller.getPlayerFiniteStateMachine(p1)).transition(PlayerStateName.START);
        verify(controller.getPlayerFiniteStateMachine(p2)).transition(PlayerStateName.START);
        verify(turnHandlerContainer).setTurnHandler(any(BuildingTurnHandler.class));
    }

    /**
     * Verify the method start initialize the color available
     * and rocket flag SomeoneSaidStart set to false
     */
    @Test
    void start_setsInitialGameContextAndSendsPhaseStartEvent() {
        turnHandler.start();

        List<RocketColor> expectedColors = List.of(
                RocketColor.BLUE, RocketColor.RED, RocketColor.YELLOW, RocketColor.GREEN
        );
        assertEquals(expectedColors, game.getGameContextBean().getRemainingRocketColor());
        assertFalse(game.getGameContextBean().getSomeoneSaidStart());
    }
}
