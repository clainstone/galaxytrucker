package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class LightPlayerTest {

    private LightPlayer lightPlayer1, lightPlayer2, lightPlayerClone;

    @BeforeEach
    void setUp() {
        lightPlayer1 = new LightPlayer("Player1", 5);
        lightPlayer2 = new LightPlayer("Player2", -3);
    }

    @Test
    void constructorTest() {
        assertEquals("Player1", lightPlayer1.getPlayerName());
        assertEquals(5,     lightPlayer1.getPlayerPos());
        assertEquals("Player2",  lightPlayer2.getPlayerName());
        assertEquals(-3,    lightPlayer2.getPlayerPos());
    }

    @Test
    void setPlayerPosition() {
        lightPlayer1.setPlayerPos(6);
        assertEquals(6, lightPlayer1.getPlayerPos());
    }

    @Test
    void equals_sameNameTrue() {
        LightPlayer other = new LightPlayer("Player1", 10);
        assertTrue(lightPlayer1.equals(other));
        assertTrue(other.equals(lightPlayer1));
    }

    @Test
    void equals_differentNameFalse() {
        assertFalse(lightPlayer1.equals(lightPlayer2));
    }

    @Test
    void equals_error() {
        assertFalse(lightPlayer1.equals(null));
        assertFalse(lightPlayer1.equals("error"));
    }

    @Test
    void clone_independentCopy() {
        lightPlayerClone = lightPlayer1.clone();
        assertEquals(lightPlayer1.getPlayerName(), lightPlayerClone.getPlayerName());
        assertEquals(lightPlayer1.getPlayerPos(),  lightPlayerClone.getPlayerPos());
        lightPlayerClone.setPlayerPos(8);
        assertEquals(5,    lightPlayer1.getPlayerPos());
        assertEquals(8, lightPlayerClone.getPlayerPos());
    }

    @Test
    void clone_equals() {
        lightPlayerClone = lightPlayer1.clone();
        assertTrue(lightPlayer1.equals(lightPlayerClone));
    }
}
