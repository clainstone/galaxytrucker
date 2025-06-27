package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CoordinatesTest {
    Coordinates coordinates;

    @BeforeEach
    void setUp() {
        coordinates = new Coordinates();
    }

    /**
     * Test setter and getter.
     */
    @Test
    void testCoordinates() {
        coordinates.setX(0);
        coordinates.setY(0);
        assertEquals(0, coordinates.getX());
        assertEquals(0, coordinates.getY());
    }
}
