package it.polimi.ingsw.model.Crew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AlienTest {
    Alien alien;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        alien = new Alien();
    }

    /**
     * Verifies that setting the isAlien flag to true
     * correctly updates the Alien’s internal state.
     */
    @Test
    public void testAlien() {
        alien.setAlien(true);
        assertTrue(alien.isAlien());
    }

    /**
     * Ensures that the Alien’s color can be set and retrieved
     * for both BROWN and PURPLE values.
     */
    @Test
    public void testColor() {
        alien.setColor(AlienColor.BROWN);
        assertEquals(AlienColor.BROWN, alien.getColor());
        alien.setColor(AlienColor.PURPLE);
        assertEquals(AlienColor.PURPLE, alien.getColor());
    }
}
