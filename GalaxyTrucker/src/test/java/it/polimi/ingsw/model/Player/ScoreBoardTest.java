package it.polimi.ingsw.model.Player;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreBoardTest {
    private ScoreBoard board;

    @BeforeEach
    void setUp() {
        board = new ScoreBoard();
    }


    /**
     * Test getters and setters.
     */
    @Test
    void setAndGetTest() {
        board.setCreditsFromCards(5);
        board.setCreditsFromSelling(5);
        board.setArrivalOrderBonus(5);
        board.setLostComponents(5);
        board.setWonCutestShip(true);
        board.setEarlyLanded(true);

        assertEquals(5, board.getCreditsFromCards());
        assertEquals(5, board.getCreditsFromSelling());
        assertEquals(5, board.getArrivalOrderBonus());
        assertEquals(5, board.getLostComponents());
        assertTrue(board.isWonCutestShip());
        assertTrue(board.isEarlyLanded());
    }


    /**
     * Test clone().
     */
    @Test
    void clone_independentCopy() {
        board.setCreditsFromCards(5);
        board.setCreditsFromSelling(5);
        board.setArrivalOrderBonus(5);
        board.setLostComponents(5);
        board.setWonCutestShip(true);
        board.setEarlyLanded(false);

        ScoreBoard copy = board.clone();
        assertEquals(board.getCreditsFromCards(), copy.getCreditsFromCards());
        assertEquals(board.getCreditsFromSelling(), copy.getCreditsFromSelling());
        assertEquals(board.getArrivalOrderBonus(), copy.getArrivalOrderBonus());
        assertEquals(board.getLostComponents(), copy.getLostComponents());
        assertEquals(board.isWonCutestShip(), copy.isWonCutestShip());
        assertEquals(board.isEarlyLanded(), copy.isEarlyLanded());
        assertNotSame(board, copy);

        board.setCreditsFromCards(10);
        board.setWonCutestShip(false);
        assertEquals(5, copy.getCreditsFromCards());
        assertTrue(copy.isWonCutestShip());

        copy.setCreditsFromSelling(20);
        copy.setEarlyLanded(true);
        assertEquals(5, board.getCreditsFromSelling());
        assertFalse(board.isEarlyLanded());
    }
}
