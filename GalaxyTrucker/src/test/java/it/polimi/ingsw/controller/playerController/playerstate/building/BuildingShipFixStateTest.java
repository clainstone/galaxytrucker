package it.polimi.ingsw.controller.playerController.playerstate.building;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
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

public class BuildingShipFixStateTest {

    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private BuildingShipFixState state;
    private BuildingShipFixState state2;

    @BeforeEach
    void setup() throws Exception {
        player  = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);

        game = TestUtils.createGame(List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));

        Ship validShip = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player .setShip(validShip);
        player2.setShip(TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json"));

        controller = TestUtils.createFakeGameController(game);
        fsm  = spy(new PlayerFiniteStateMachine(player,  game, controller));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        state  = new BuildingShipFixState(game, fsm,  PlayerStateName.BUILDING_SHIP_FIX);
        state2 = new BuildingShipFixState(game, fsm2, PlayerStateName.BUILDING_SHIP_FIX);
        fsm .setCurrentState(state);
        fsm2.setCurrentState(state2);
    }

    @Test
    void automaticAction_offline_clearsShipAddsToDiscardMarksLostAndEndsTurn() {
    }

    @Test
    void checkShip_validShip_transitionsToEmptyHand() {
    }

    @Test
    void checkShip_invalidShip_sendsErrorAndStaysInFix() {
    }

    @Test
    void deleteComponent_validCoordinates_removesComponentAndTransitionsToEmptyHand() {
    }

    @Test
    void deleteComponent_invalidCoordinates_sendsErrorNoTransition() {
    }

    @Test
    void debugGoToEmptyHand_customMode_transitionsToEmptyHand() {
    }
}
