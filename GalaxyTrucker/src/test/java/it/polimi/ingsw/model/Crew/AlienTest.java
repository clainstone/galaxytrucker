package it.polimi.ingsw.model.Crew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AlienTest {
    Alien alien;

    @BeforeEach
    public void setUp() {
        alien = new Alien();
    }

    @Test
    public void testAlien() {
        alien.setAlien(true);
        assertTrue(alien.isAlien());
    }

    @Test
    public void testColor() {
        alien.setColor(AlienColor.BROWN);
        assertEquals(AlienColor.BROWN, alien.getColor());
        alien.setColor(AlienColor.PURPLE);
        assertEquals(AlienColor.PURPLE, alien.getColor());
    }
}
