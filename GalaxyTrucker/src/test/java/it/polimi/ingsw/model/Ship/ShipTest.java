package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {
    private Ship ship;

/*================================PUBBLIC METHODS AREA==================================*/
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

        assertEquals(ship.getShipGrid().getCabins(), ship.getCabins());
        assertEquals(ship.getShipGrid().getCannons(), ship.getCannons());
        assertEquals(ship.getShipGrid().getEngines(), ship.getEngines());
        assertEquals(ship.getShipGrid().getShields(), ship.getShields());
        assertEquals(ship.getShipGrid().getCargoBayes(), ship.getCargoBays());
        assertEquals(ship.getShipGrid().getBatteries(), ship.getBatteries());
    }

    @Test
    public void testUniversalConnector_ShouldNotAddError() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }

    @Test
    public void testSingleConnector_ShouldNotAddError() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship_single_connector.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }

    @Test
    public void testDoubleConnector_ShouldNotAddError() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship/valid_ship_double_connector.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
    }

    @Test
    public void smoothToSingle_ShouldAddError() throws Exception {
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
    public void smoothToDouble_ShouldAddError() throws Exception {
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
    public void smoothToUniversal_ShouldAddError() throws Exception {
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
    public void smoothToSmooth_ShouldNotAddError() throws Exception {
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
    public void singleToSingle_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/single_to_single.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasMismatchError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH);
        assertFalse(hasMismatchError);
    }

    @Test
    public void doubleToDouble_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/double_to_double.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasMismatch = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH);
        assertFalse(hasMismatch);
    }

    @Test
    public void singleToDouble_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/single_to_double.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1); // posizione di S1
        assertTrue(found);
    }

    @Test
    public void doubleToSingle_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/double_to_single_error.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void singleToNull_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/single_to_null.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasMismatchError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH);
        assertFalse(hasMismatchError);
    }

    @Test
    public void doubleToNull_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/double_to_null.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertFalse(found);
    }

    @Test
    public void universalToSingle_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/universal_to_single.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasMismatchError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH);
        assertFalse(hasMismatchError);
    }

    @Test
    public void universalToDouble_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/universal_to_double.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasMismatchError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH);
        assertFalse(hasMismatchError);
    }

    @Test
    public void universalToNull_ShouldNoTAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/connectorMismatch/universal_to_null.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CONNECTOR_MISMATCH
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertFalse(found);
    }

    @Test
    public void engineWithFreeSpaceBehind_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_clear_behind.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasEngineBlocked = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_BLOCKED);
        assertFalse(hasEngineBlocked);
    }

    @Test
    public void engineBlockedByComponent_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_blocked_by_component.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_BLOCKED
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void engineCorrectDirection_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_correct_direction.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasWrongDirection = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_WRONG_DIRECTION
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertFalse(hasWrongDirection);
    }

    @Test
    public void engineFacingNorth_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_wrong_direction_north.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_WRONG_DIRECTION
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void engineFacingEast_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_wrong_direction_east.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_WRONG_DIRECTION
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void engineFacingWest_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/engine/engine_wrong_direction_west.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.ENGINE_WRONG_DIRECTION
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void cannonFacingComponent_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/cannon/cannon_blocked_north.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CANNON_BLOCKED
                        && e.getCoordinates().getX() == 1
                        && e.getCoordinates().getY() == 1);
        assertTrue(found);
    }

    @Test
    public void cannonFacingOutOfShip_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/cannon/cannon_north_border.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasBlockedError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CANNON_BLOCKED);
        assertFalse(hasBlockedError);
    }

    @Test
    public void cannonFacingEmptySpace_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/cannon/cannon_facing_void.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasBlockedError = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.CANNON_BLOCKED);
        assertFalse(hasBlockedError);
    }

    @Test
    public void singleComponentInsideBounds_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/outOfBounds/valid_single_component.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasOutOfBounds = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.OUT_OF_BOUNDS);
        assertFalse(hasOutOfBounds);
    }

    @Test
    public void singleComponentOutOfBounds_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/outOfBounds/forbidden_single_component.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean found = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.OUT_OF_BOUNDS
                        && e.getCoordinates().getX() == 0
                        && e.getCoordinates().getY() == 0);
        assertTrue(found);
    }

    @Test
    public void multipleComponentsAllOutOfBounds_ShouldAddErrors() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/outOfBounds/multiple_all_forbidden.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        long count = errors.stream()
                .filter(e -> e.getAssemblyErrorType() == AssemblyErrorType.OUT_OF_BOUNDS)
                .count();
        assertEquals(2, count);
    }

    @Test
    public void multipleComponents_OneOutOfBounds_ShouldAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/outOfBounds/multiple_with_one_forbidden.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        long count = errors.stream()
                .filter(e -> e.getAssemblyErrorType() == AssemblyErrorType.OUT_OF_BOUNDS)
                .count();
        assertEquals(2, count);
    }

    @Test
    public void allComponentsOnValidCoordinates_ShouldNotAddError() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/outOfBounds/all_valid_coordinates.json");

        ship.checkShip();
        List<ShipError> errors = ship.getErrorList();

        System.out.println("Errori trovati:");
        for (ShipError error : errors) {
            System.out.println("  Tipo: " + error.getAssemblyErrorType());
            System.out.println("  Coordinate: (" + error.getCoordinates().getX() + "," + error.getCoordinates().getY() + ")");
        }

        boolean hasOutOfBounds = errors.stream()
                .anyMatch(e -> e.getAssemblyErrorType() == AssemblyErrorType.OUT_OF_BOUNDS);
        assertFalse(hasOutOfBounds);
    }

    @Test
    public void testGetComponentAt_presentComponent() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/general/general_component.json");
        Coordinates coordinates = new Coordinates(2, 2);
        ShipComponent component = ship.getComponentAt(coordinates);
        assertNotNull(component);
        assertEquals("C1", component.getId());
        assertEquals("CABIN", component.getName());
    }

    @Test
    public void testGetComponentAt_emptyCoordinates_throwsException() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/general/general_component.json");
        Coordinates coordinates = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, () -> ship.getComponentAt(coordinates));
    }

    @Test
    public void testGetComponentAt_invalidCoordinates_throwsException() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/general/general_component.json");
        Coordinates coordinates = new Coordinates(-1, 0);
        assertThrows(InvalidIndexException.class, () -> ship.getComponentAt(coordinates));
    }

    @Test
    public void noConnectors_ShouldReturnZero() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/no_connectors.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(0, result);
    }

    @Test
    public void allSidesConnectorsWithNoAdjacent_ShouldReturnFour() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/all_sides_connectors_no_adjacent.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(4, result);
    }

    @Test
    public void allSidesConnectorsWithMatchingAdjacent_ShouldReturnZero() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/all_connected_sides.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(0, result);
    }

    @Test
    public void someSidesConnectorsWithNoAdjacent_ShouldReturnTwo() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/some_connectors.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(2, result);
    }

    @Test
    public void connectorFacingOutOfBounds_ShouldBeCounted() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/connector_on_border.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(1, result);
    }

    @Test
    public void connectorFacingEmptyCell_ShouldBeCounted() throws Exception {
        Ship ship = loadShipFromJson("shipGrid/exposedConnectors/connector_to_empty.json");

        int result = ship.getNumOfExposedConnectors();
        System.out.println("Numero di connettori esposti: " + result);

        assertEquals(1, result);
    }


    private Ship loadShipFromJson(String path) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new Jdk8Module());

        InputStream resource = getClass().getClassLoader().getResourceAsStream(path);
        List<List<ShipComponent>> jsonGrid = mapper.readValue(resource, new TypeReference<>() {
        });

        Ship ship = new Ship(false);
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


