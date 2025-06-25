package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightRouteTest {

    private FlightRoute route;
    private final String p1 = "Player 1";
    private final String p2 = "Player 2";
    private final String p3 = "Player 3";
    private final String p4 = "Player 4";

    @BeforeEach
    void setUp() {
        route = new FlightRoute(false);
    }

    @Test
    void setStartingPos_addPlayer() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        List<String> names = route.getPlayersOrderNicknameList();
        assertEquals(1, names.size());
        assertEquals(p1, names.getFirst());
    }

    @Test
    void setStartingPos_throwsAlreadyTakenPositionException() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 2);
        assertThrows(AlreadyTakenPositionException.class, () -> route.setStartingPos(p2, 2));
    }

    @Test
    void getPlayersOrderNicknameList() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.setStartingPos(p3, 3);
        route.setStartingPos(p4, 4);
        List<String> names = route.getPlayersOrderNicknameList();
        assertEquals(List.of(p1, p2, p3, p4), names);
    }

    @Test
    void addPlayerPos_positiveSteps_movesPlayerForwardCorrectly() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.addPlayerPos(p2, 1);
        int actualPos = route.getPlayerActualPosition(p2);
        assertEquals(route.getSecondStartingPos() + 1, actualPos);
        assertEquals(-2, route.getPlayerActualPosition(p2));
        assertEquals(0, route.getPlayerActualPosition(p1));
        assertEquals(2, route.getPlayerPosition(p2));

    }

    @Test
    void addPlayerPos_negativeSteps_movesPlayerBackwardCorrectly() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        int before = route.getPlayerActualPosition(p2);
        route.addPlayerPos(p2, -1);
        assertEquals(before - 1, route.getPlayerActualPosition(p2));
        assertEquals(2, route.getPlayerPosition(p2));
    }

    @Test
    void addPlayerPos_wrapsAroundBeyondMaxPos_movesCorrectly() throws AlreadyTakenPositionException {
        route = new FlightRoute(false);
        route.setStartingPos(p1, 1);
        int max = route.getMaxPos();
        route.addPlayerPos(p1, max + 2);
        assertEquals(route.getFirstStartingPos() + max + 2, route.getPlayerActualPosition(p1));
    }

    @Test
    void addPlayerPos_withCollision_skipsOccupiedSlots() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.addPlayerPos(p2, 4);
        route.addPlayerPos(p1, 1);
        assertEquals(1, route.getPlayerActualPosition(p1));
    }

    @Test
    void checkDoubled_noDouble() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertFalse(route.checkDoubled(p2));
    }

    @Test
    void checkDoubled_double() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        int max = route.getMaxPos();
        route.addPlayerPos(p1, max + 1);
        assertTrue(route.checkDoubled(p2));
    }

    @Test
    void getPlayerPosition_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertEquals(1, route.getPlayerPosition(p1));
        assertEquals(2, route.getPlayerPosition(p2));
    }

    @Test
    void getPlayerActualPosition_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertEquals(0, route.getPlayerActualPosition(p1));
        assertEquals(-3, route.getPlayerActualPosition(p2));
    }

    @Test
    void removePlayer_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.removePlayer(p1);
        assertFalse(route.getPlayersOrderNicknameList().contains(p1));
        assertTrue(route.getPlayersOrderNicknameList().contains(p2));
    }

    @Test
    void removePlayer_GetPlayerPosition() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.removePlayer(p1);
        assertEquals(0, route.getPlayerPosition(p1));
    }

    @Test
    void clone_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        FlightRoute cloned = route.clone();
        route.addPlayerPos(p1, 5);
        assertEquals(0, cloned.getPlayerActualPosition(p1));
    }

    @Test
    void getPlayerPosition_unknownPlayer_returnsZero() {
        assertEquals(0, route.getPlayerPosition("Unknown"));
    }
}
