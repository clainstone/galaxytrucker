package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.components.Coordinates;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ShipErrorTest {

/*================================PUBBLIC METHODS AREA==================================*/
    @Test
    public void testGetCoordinates() {
        Coordinates coordinates = new Coordinates(2, 3);
        ShipError error = new ShipError(coordinates, AssemblyErrorType.CONNECTOR_MISMATCH);

        assertEquals(coordinates, error.getCoordinates());
        assertEquals(2, error.getCoordinates().getX());
        assertEquals(3, error.getCoordinates().getY());
    }

    @Test
    public void testGetAssemblyErrorType() {
        ShipError error = new ShipError(new Coordinates(1, 1), AssemblyErrorType.OUT_OF_BOUNDS);
        assertEquals(AssemblyErrorType.OUT_OF_BOUNDS, error.getAssemblyErrorType());
    }
}
