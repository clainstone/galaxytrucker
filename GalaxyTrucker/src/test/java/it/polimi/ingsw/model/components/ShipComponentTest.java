package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipComponentTest {
    Cannon cannon;

    @BeforeEach
    public void setUp() {
        cannon = new Cannon(
                new Side(SideType.CANNON_HEAD),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                true
        );

        cannon.setId("007");
        cannon.setName("Giosia");
        cannon.setCoordinates(new Coordinates(1, 1));
        cannon.setIsDouble(true);
        cannon.setLoadType(LoadType.CANNON);
        cannon.setIsSoldered(true);
        cannon.setCanBePutBack(false);
    }

    @Test
    public void testRotateCounterclockwise(){
        Side originalNorth = cannon.getNorth();
        Side originalSouth = cannon.getSouth();
        Side originalEast = cannon.getEast();
        Side originalWest = cannon.getWest();

        cannon.rotate(RotateDirection.COUNTERCLOCKWISE);
        assertEquals(originalEast, cannon.getNorth());
        assertEquals(originalSouth, cannon.getEast());
        assertEquals(originalWest, cannon.getSouth());
        assertEquals(originalNorth, cannon.getWest());
    }

    @Test
    public void testRotateClockwise(){
        Side originalNorth = cannon.getNorth();
        Side originalSouth = cannon.getSouth();
        Side originalEast = cannon.getEast();
        Side originalWest = cannon.getWest();

        cannon.rotate(RotateDirection.CLOCKWISE);

        assertEquals(originalWest, cannon.getNorth());
        assertEquals(originalNorth, cannon.getEast());
        assertEquals(originalEast, cannon.getSouth());
        assertEquals(originalSouth, cannon.getWest());
    }

    @Test
    public void testNullRotate(){
        assertThrows(IllegalArgumentException.class, ()-> cannon.rotate(null));
        assertThrows(IllegalArgumentException.class, ()-> cannon.rotate(RotateDirection.valueOf("test")));
    }

    @Test
    public void testSolderedFlag(){
        cannon.setIsSoldered(true);
        assertTrue(cannon.getIsSoldered());
    }

    @Test
    public void testCanBePutBack(){
        cannon.setCanBePutBack(true);
        assertTrue(cannon.canBePutBack());
    }

}
