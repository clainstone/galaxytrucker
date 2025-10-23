package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightRouteTest {

    private final String p1 = "Player 1";
    private final String p2 = "Player 2";
    private final String p3 = "Player 3";
    private final String p4 = "Player 4";
    private FlightRoute route;

    @BeforeEach
    void setUp() {
        route = new FlightRoute(false);
    }

    /**
     * setStartingPos should add a single player at position 1.
     */
    @Test
    void setStartingPos_addPlayer() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        List<String> names = route.getPlayersOrderNicknameList();
        assertEquals(1, names.size());
        assertEquals(p1, names.getFirst());
    }

    /**
     * setStartingPos should throw if two players pick the same slot.
     */
    @Test
    void setStartingPos_throwsAlreadyTakenPositionException() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 2);
        assertThrows(AlreadyTakenPositionException.class, () -> route.setStartingPos(p2, 2));
    }

    /**
     * getPlayersOrderNicknameList should return all names in order.
     */
    @Test
    void getPlayersOrderNicknameList() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.setStartingPos(p3, 3);
        route.setStartingPos(p4, 4);
        List<String> names = route.getPlayersOrderNicknameList();
        assertEquals(List.of(p1, p2, p3, p4), names);
    }

    /**
     * addPlayerPos with positive steps should move a player forward.
     */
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

    /**
     * addPlayerPos with negative steps should move a player backward.
     */
    @Test
    void addPlayerPos_negativeSteps_movesPlayerBackwardCorrectly() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        int before = route.getPlayerActualPosition(p2);
        route.addPlayerPos(p2, -1);
        assertEquals(before - 1, route.getPlayerActualPosition(p2));
        assertEquals(2, route.getPlayerPosition(p2));
    }

    /**
     * addPlayerPos should wrap around when steps exceed maxPos.
     */
    @Test
    void addPlayerPos_MaxPosTest() throws AlreadyTakenPositionException {
        route = new FlightRoute(false);
        route.setStartingPos(p1, 1);
        int max = route.getMaxPos();
        route.addPlayerPos(p1, max + 2);
        assertEquals(route.getFirstStartingPos() + max + 2, route.getPlayerActualPosition(p1));
    }

    /**
     * addPlayerPos should skip over occupied slots.
     */
    @Test
    void addPlayerPos_skipsOccupiedSlots() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.addPlayerPos(p2, 4);
        route.addPlayerPos(p1, 1);
        assertEquals(1, route.getPlayerActualPosition(p1));
    }

    /**
     * checkDoubled should return false if no one has lapped the player.
     */
    @Test
    void checkDoubled_noDouble() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertFalse(route.checkDoubled(p2));
    }

    /**
     * checkDoubled should return true when a player is lapped.
     */
    @Test
    void checkDoubled_double() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        int max = route.getMaxPos();
        route.addPlayerPos(p1, max + 1);
        assertTrue(route.checkDoubled(p2));
    }

    /**
     * getPlayerPosition should report the correctly position.
     */
    @Test
    void getPlayerPosition_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertEquals(1, route.getPlayerPosition(p1));
        assertEquals(2, route.getPlayerPosition(p2));
    }

    /**
     * getPlayerActualPosition should return the raw slot coordinate.
     */
    @Test
    void getPlayerActualPosition_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        assertEquals(0, route.getPlayerActualPosition(p1));
        assertEquals(-3, route.getPlayerActualPosition(p2));
    }

    /**
     * removePlayer should drop a player from the route list.
     */
    @Test
    void removePlayer_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.setStartingPos(p2, 2);
        route.removePlayer(p1);
        assertFalse(route.getPlayersOrderNicknameList().contains(p1));
        assertTrue(route.getPlayersOrderNicknameList().contains(p2));
    }

    /**
     * After removal, getPlayerPosition for removed player returns zero.
     */
    @Test
    void removePlayer_GetPlayerPosition() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        route.removePlayer(p1);
        assertEquals(0, route.getPlayerPosition(p1));
    }

    /**
     * clone should produce an independent copy.
     */
    @Test
    void clone_test() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        FlightRoute cloned = route.clone();
        route.addPlayerPos(p1, 5);
        assertEquals(0, cloned.getPlayerActualPosition(p1));
    }

    /**
     * getPlayerPosition for unknown nick returns zero.
     */
    @Test
    void getPlayerPosition_unknownPlayer_returnsZero() {
        assertEquals(0, route.getPlayerPosition("Unknown"));
    }

    /**
     * getThirdStartingPos should return -5 for a standard route.
     */
    @Test
    void getThirdAndFourthStartingPos() {
        assertEquals(-5, route.getThirdStartingPos());
        assertEquals(-6, route.getFourthStartingPos());
    }

    /**
     * getPlayersOrderList returns a copy—mutating it does not change the route.
     */
    @Test
    void getPlayersOrderList_defensiveCopy() throws AlreadyTakenPositionException {
        route.setStartingPos(p1, 1);
        ArrayList<LightPlayer> copy = route.getPlayersOrderList();
        copy.clear();
        assertEquals(1, route.getPlayersOrderNicknameList().size());
    }

    /**
     * addPlayerPos on empty route should not throw and should log error.
     */
    @Test
    void addPlayerPos_onEmpty_doesNothing() {
        FlightRoute empty = new FlightRoute(false);
        assertTrue(empty.getPlayersOrderNicknameList().isEmpty());
        empty.addPlayerPos("nobody", 5);
        assertTrue(empty.getPlayersOrderNicknameList().isEmpty());
    }
}
