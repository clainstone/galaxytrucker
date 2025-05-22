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
        ship = loadShipFromJson("shipGrid/test_grid.json");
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
    public void testCheckShip_NoErrors() throws Exception {
        Ship validShip = loadShipFromJson("shipGrid/valid_ship.json");

        validShip.checkShip();
        assertTrue(validShip.getErrorList().isEmpty());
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


