package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightBoardTest {
    private Game game;
    private Player p1, p2;
    private FlightBoard flightBoardTrial, flightBoardStd;

    @BeforeEach
    void setUp() throws Exception {
        p1 = TestUtils.createPlayer("Player1");
        p2 = TestUtils.createPlayer("Player2");
        game = TestUtils.createGame(List.of(p1, p2), List.of(RocketColor.RED, RocketColor.BLUE));
        flightBoardStd = new FlightBoard(false, game);
        game.setFlightBoard(flightBoardStd);
        TestUtils.populateCoveredPoolFromJson(game);
        flightBoardTrial = new FlightBoard(true, game);
    }

    @Test
    void constructor_std() {
        assertEquals(3, flightBoardStd.getFirstDeck().size());
        assertEquals(12, flightBoardStd.getGameDeck().size());
    }

    @Test
    void constructor_trial() {
        assertNull(flightBoardTrial.getFirstDeck());
        assertEquals(8, flightBoardTrial.getGameDeck().size());
    }

    @Test
    void dice_roll_Test() {
        flightBoardStd.rollDice();
        int value = flightBoardStd.getDiceValue();
        assertTrue(value >= 2 && value <= 12);
    }

    @Test
    void setStartingPos_validPosition() throws Exception {
        flightBoardStd.setStartingPos(p1, 2);
        flightBoardStd.setStartingPos(p2, 1);
        var order = flightBoardStd.getPlayersOrderNicknameList();
        assertEquals(List.of("Player2", "Player1"), order);
    }

    @Test
    void setStartingPos_Throws() throws Exception {
        assertThrows(InvalidIndexException.class, () -> flightBoardStd.setStartingPos(p1, 0));
        flightBoardStd.setStartingPos(p1, 1);
        assertThrows(AlreadyTakenPositionException.class, () -> flightBoardStd.setStartingPos(p2, 1));
    }

    @Test
    void addPlayerPos_movesPlayerCorrectly() throws Exception {
        flightBoardStd.setStartingPos(p1, 1);
        flightBoardStd.setStartingPos(p2, 2);
        flightBoardStd.addPlayerPos(p1.getNickname(), 2);
        assertEquals(1, flightBoardStd.getPlayerPosition(p1.getNickname()));
    }

    @Test
    void componentPool_uncoverAndRemove() throws Exception {
        ArrayList<ShipComponent> covered = flightBoardStd.getComponentPool().getCoveredTiles();
        ShipComponent uncoveredComp = covered.getFirst();
        flightBoardStd.addUncoveredTile(uncoveredComp);

        int before = flightBoardStd.getComponentPool().getUncoveredTiles().size();
        ShipComponent comp = flightBoardStd.removeUncoveredComponent(Integer.parseInt(uncoveredComp.getId()));
        assertNotNull(comp);
        assertEquals(before - 1, flightBoardStd.getComponentPool().getUncoveredTiles().size());
    }

    @Test
    void uncoverCoveredComponent_emptyCovered() {
        flightBoardStd.getComponentPool().setCoveredTiles(new ArrayList<>());
        assertThrows(EmptyComponentPoolException.class, () -> flightBoardStd.getComponentPool().uncoverCoveredComponent());
    }

    @Test
    void removeUncovered_invalidId_throwsInvalidIndexException() {
        assertThrows(InvalidIndexException.class, () -> flightBoardStd.removeUncoveredComponent(-999));
    }

    @Test
    void addUncoveredTile_increasesUncovered() {
        ShipComponent comp = flightBoardStd.getComponentPool().getCoveredTiles().getFirst();
        int before = flightBoardStd.getComponentPool().getUncoveredTiles().size();
        flightBoardStd.addUncoveredTile(comp);
        assertEquals(before + 1, flightBoardStd.getComponentPool().getUncoveredTiles().size());
    }

    @Test
    void toDTO_toEntity_test() {
        flightBoardStd.toDTO();
        FlightBoard clone = flightBoardStd.clone();
        clone.toEntity();
        assertEquals(flightBoardStd.getGameDeck().size(), clone.getGameDeck().size());
    }
}
