package it.polimi.ingsw.model.Components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CoordinatesTest {
    Coordinates coordinates;

    @BeforeEach
    public void setUp() {
        coordinates = new Coordinates();
    }

    @Test
    public void testCoordinates() {
        coordinates.setX(0);
        coordinates.setY(0);
        assertEquals(0, coordinates.getX());
        assertEquals(0, coordinates.getY());
    }
}
