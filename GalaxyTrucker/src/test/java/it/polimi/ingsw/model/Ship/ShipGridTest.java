package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.Shield;
import it.polimi.ingsw.model.components.ShipComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ShipGridTest {

    ShipGrid shipGrid;

    @BeforeEach
    public void setUp() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new Jdk8Module());

        InputStream resource = getClass().getClassLoader().getResourceAsStream("shipgrid/valid_grid.json");
        List<List<ShipComponent>> jsonGrid = mapper.readValue(resource, new TypeReference<>(){});

        shipGrid = new ShipGrid();
        ArrayList<ArrayList<Optional<ShipComponent>>> grid = new ArrayList<>();
        for (int y = 0; y < jsonGrid.size(); y++) {
            ArrayList<Optional<ShipComponent>> row = new ArrayList<>();
            for (int x = 0; x < jsonGrid.get(y).size(); x++) {
                ShipComponent shipComponent = jsonGrid.get(y).get(x);
                if(shipComponent != null) {
                    shipComponent.setCoordinates(new Coordinates(x, y));
                    row.add(Optional.of(shipComponent));
                } else {
                    row.add(Optional.empty());
                }
            }
            grid.add(row);
        }
        shipGrid.setConfiguration(grid);
    }

    @Test
    public void testGridDimensions() {
        assertEquals(5, shipGrid.getHEIGHT());
        assertEquals(7, shipGrid.getWIDTH());
    }

    @Test
    public void testColorAlienPresent() throws Exception {
        Coordinates cabinCoordinates = new Coordinates(2, 2);
        shipGrid.addAlienAt(cabinCoordinates, AlienColor.BROWN);
        assertTrue(shipGrid.isBrownAlienPresent());
        assertFalse(shipGrid.isPurpleAlienPresent());
    }

    /*
    @Test
    public void testProtectedDirections() throws Exception {
        Shield shield = shipGrid.getShields().getFirst();
        shield.activate();
        ArrayList<Direction> protectedDirections = shipGrid.calcShieldProtectedDirections();
        assertNotNull(protectedDirections);
        assertFalse(protectedDirections.isEmpty());
        assertEquals(protectedDirections, shipGrid.getProtectedDirections());
    }
     */
}