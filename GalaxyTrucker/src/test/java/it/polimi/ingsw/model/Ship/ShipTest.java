package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {
    private Ship ship;

    @BeforeEach
    public void setUp() throws Exception {
        ship = loadShipFromJson("shipGrid/test_ship/test_grid.json");
    }

    @Test
    public void testShipComponentGetters() {
        assertNotNull(ship.getCabins());
        assertNotNull(ship.getCannons());
        assertNotNull(ship.getEngines());
        assertNotNull(ship.getShields());
        assertNotNull(ship.getCargoBays());
        assertNotNull(ship.getBatteries());
        assertNotNull(ship.getErrorList());

        assertEquals(ship.getShipgrid().getCabins(), ship.getCabins());
        assertEquals(ship.getShipgrid().getCannons(), ship.getCannons());
        assertEquals(ship.getShipgrid().getEngines(), ship.getEngines());
        assertEquals(ship.getShipgrid().getShields(), ship.getShields());
        assertEquals(ship.getShipgrid().getCargoBayes(), ship.getCargoBays());
        assertEquals(ship.getShipgrid().getBatteries(), ship.getBatteries());
    }

    @Test
    public void testCheckShip_NoErrorsUniConnector() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }

    @Test
    public void testCheckShip_NoErrorsSingleConnector() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship_single_connector.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }


    @Test
    public void testCheckShip_NoErrorsDoubleConnector() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship_double_connector.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }

    @Test
    public void testSmoothAdjacentToSingleConnector() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_adjacent_single_error.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();
        assertFalse(errors.isEmpty());

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR
                        && e.getCoordinates().getX() == 2
                        && e.getCoordinates().getY() == 3);
        assertTrue(found);
    }

    @Test
    public void testSmoothAdjacentToDoubleConnector() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_adjacent_single_error.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();
        assertFalse(errors.isEmpty());

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR
                        && e.getCoordinates().getX() == 2
                        && e.getCoordinates().getY() == 3);
        assertTrue(found);
    }

    @Test
    public void testSmoothAdjacentToUniversalConnector() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_adjacent_universal_error.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();
        assertFalse(errors.isEmpty());

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR
                        && e.getCoordinates().getX() == 2
                        && e.getCoordinates().getY() == 2);
        assertTrue(found);
    }

    @Test
    public void smoothAdjacentToSmooth_SmoothToSmooth() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_no_error.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasSmoothError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
        assertFalse(hasSmoothError);

        boolean hasFragmented = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SHIP_FRAGMENTED);
        assertTrue(hasFragmented);
    }

    @Test
    public void isolatedSmoothComponent_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_single.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasSmoothError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
        assertFalse(hasSmoothError);
    }

    @Test
    public void smoothAdjacentToNull_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/smooth_error/smooth_adjacent_to_null.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasSmoothError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
        assertFalse(hasSmoothError);
    }

    private Ship loadShipFromJson(String path) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new Jdk8Module());

        InputStream resource = getClass().getClassLoader().getResourceAsStream(path);
        List<List<ShipComponent>> jsonGrid = mapper.readValue(resource, new TypeReference<>() {});

        Ship ship = new Ship(new ReentrantLock(), false);
        for (int y = 0; y < jsonGrid.size(); y++) {
            for (int x = 0; x < jsonGrid.get(y).size(); x++) {
                ShipComponent component = jsonGrid.get(y).get(x);
                if (component != null) {
                    component.setCoordinates(new Coordinates(x, y));
                    ship.setComponentAt(new Coordinates(x, y), component);
                }
            }
        }
        return ship;
    }

}


