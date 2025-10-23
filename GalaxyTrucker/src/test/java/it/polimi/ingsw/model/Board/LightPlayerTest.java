package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LightPlayerTest {

    private LightPlayer lightPlayer1, lightPlayer2, lightPlayerClone;

    @BeforeEach
    void setUp() {
        lightPlayer1 = new LightPlayer("Player1", 5);
        lightPlayer2 = new LightPlayer("Player2", -3);
    }

    /**
     * Constructor and getters should return the values passed in.
     */
    @Test
    void constructorLightPlayerTest() {
        assertEquals("Player1", lightPlayer1.getPlayerName());
        assertEquals(5, lightPlayer1.getPlayerPos());
        assertEquals("Player2", lightPlayer2.getPlayerName());
        assertEquals(-3, lightPlayer2.getPlayerPos());
    }

    /**
     * setPlayerPos should update the position.
     */
    @Test
    void setPlayerPosition() {
        lightPlayer1.setPlayerPos(6);
        assertEquals(6, lightPlayer1.getPlayerPos());
    }

    /**
     * Two LightPlayers with same name should be equal, regardless of position.
     */
    @Test
    void equals_sameNameTrue() {
        LightPlayer other = new LightPlayer("Player1", 10);
        assertEquals(lightPlayer1, other);
        assertEquals(other, lightPlayer1);
    }

    /**
     * Different names should not be equal.
     */
    @Test
    void equals_differentNameFalse() {
        assertNotEquals(lightPlayer1, lightPlayer2);
    }

    /**
     * equals(null) and equals("error") must return false.
     */
    @Test
    void equals_error() {
        assertFalse(lightPlayer1.equals(null));
        assertFalse(lightPlayer1.equals("error"));
    }

    /**
     * clone() should produce an independent copy that is equal by name but not the same instance.
     */
    @Test
    void clone_independentCopy() {
        lightPlayerClone = lightPlayer1.clone();
        assertEquals(lightPlayer1.getPlayerName(), lightPlayerClone.getPlayerName());
        assertEquals(lightPlayer1.getPlayerPos(), lightPlayerClone.getPlayerPos());
        lightPlayerClone.setPlayerPos(8);
        assertEquals(5, lightPlayer1.getPlayerPos());
        assertEquals(8, lightPlayerClone.getPlayerPos());
    }
}
