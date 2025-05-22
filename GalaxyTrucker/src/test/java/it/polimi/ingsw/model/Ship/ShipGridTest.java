package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.components.RotateDirection;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.components.*;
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

        InputStream resource = getClass().getClassLoader().getResourceAsStream("shipGrid/valid_grid.json");
        List<List<ShipComponent>> jsonGrid = mapper.readValue(resource, new TypeReference<>(){});

        shipGrid = new ShipGrid(false);

        for (int y = 0; y < jsonGrid.size(); y++) {
            for (int x = 0; x < jsonGrid.get(y).size(); x++) {
                ShipComponent component = jsonGrid.get(y).get(x);
                if (component != null) {
                    component.setCoordinates(new Coordinates(x, y));
                    shipGrid.setComponentAt(new Coordinates(x, y), component);
                }
            }
        }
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

    @Test
    public void testProtectedDirections() throws Exception {
        Shield shield = shipGrid.getShields().getFirst();
        shield.activate();
        ArrayList<Direction> protectedDirections = shipGrid.calcShieldProtectedDirections();
        assertNotNull(protectedDirections);
        assertFalse(protectedDirections.isEmpty());
        assertEquals(protectedDirections, shipGrid.getProtectedDirections());
    }

    @Test
    public void testCabin() throws Exception {
        ArrayList<Cabin> cabins = shipGrid.getCabins();
        Cabin cabin = shipGrid.getCabins().getFirst();
        assertNotNull(cabin);
        assertFalse(cabins.isEmpty());
        assertEquals(cabins, shipGrid.getCabins());
        assertEquals(cabin, shipGrid.getCabins().getFirst());
    }

    @Test
    public void testCargoBayes() throws Exception {
        ArrayList<CargoBay> cargoBays = shipGrid.getCargoBayes();
        CargoBay cargoBay = shipGrid.getCargoBayes().getFirst();
        assertNotNull(cargoBay);
        assertFalse(cargoBays.isEmpty());
        assertEquals(cargoBays, shipGrid.getCargoBayes());
        assertEquals(cargoBay, shipGrid.getCargoBayes().getFirst());
    }

    @Test
    public void testGetEngines() throws Exception {
        ArrayList<Engine> engines = shipGrid.getEngines();
        Engine engine = shipGrid.getEngines().getFirst();
        assertNotNull(engine);
        assertFalse(engines.isEmpty());
        assertEquals(engines, shipGrid.getEngines());
        assertEquals(engine, shipGrid.getEngines().getFirst());
    }

    @Test
    public void testGetBattery() throws Exception {
        ArrayList<Battery> batteries = shipGrid.getBatteries();
        Battery battery = shipGrid.getBatteries().getFirst();
        assertNotNull(battery);
        assertFalse(batteries.isEmpty());
        assertEquals(batteries, shipGrid.getBatteries());
        assertEquals(battery, shipGrid.getBatteries().getFirst());
    }

    @Test
    public void testGetCannon() throws Exception {
        ArrayList<Cannon> cannons = shipGrid.getCannons();
        Cannon cannon = shipGrid.getCannons().getFirst();
        assertNotNull(cannon);
        assertFalse(cannons.isEmpty());
        assertEquals(cannons, shipGrid.getCannons());
        assertEquals(cannon, shipGrid.getCannons().getFirst());
    }

    @Test
    public void testGetShields() throws Exception {
        ArrayList<Shield> shields = shipGrid.getShields();
        Shield shield = shipGrid.getShields().getFirst();
        assertNotNull(shield);
        assertFalse(shields.isEmpty());
        assertEquals(shields, shipGrid.getShields());
        assertEquals(shield, shipGrid.getShields().getFirst());
    }

    @Test
    public void testGetNumOfComponents() {
        assertEquals(10, shipGrid.getNumOfComponents());
    }

    @Test
    public void testGetNumOfHumansAndCrew() throws Exception {
        Coordinates starterCabin = new Coordinates(1, 2);
        Coordinates normalCabin = new Coordinates(2, 2);

        shipGrid.addHumanAt(starterCabin);
        assertEquals(1, shipGrid.getNumOfHumans());
        shipGrid.addHumanAt(starterCabin);
        assertEquals(2, shipGrid.getNumOfHumans());
        shipGrid.addAlienAt(normalCabin, AlienColor.BROWN);
        assertEquals(3, shipGrid.getNumOfCrewMembers());

        assertTrue(shipGrid.isBrownAlienPresent());
        assertFalse(shipGrid.isPurpleAlienPresent());
    }

    @Test
    public void testGetConfiguration(){
        ArrayList<ArrayList<Optional<ShipComponent>>> cfg = shipGrid.getConfiguration();
        assertNotNull(cfg);
        assertFalse(cfg.isEmpty());
        assertEquals(cfg, shipGrid.getConfiguration());
    }

    @Test
    public void testIsCoordinateLegal() throws InvalidIndexException {
        Coordinates legal = new Coordinates(3, 2);
        assertTrue(shipGrid.isCoordinateLegal(legal));

        Coordinates illegal = new Coordinates(3, 0);
        assertFalse(shipGrid.isCoordinateLegal(illegal));

        Coordinates outOfBoundsNegative = new Coordinates(-1, 2);
        assertThrows(InvalidIndexException.class, () -> shipGrid.isCoordinateLegal(outOfBoundsNegative));

        Coordinates outOfBoundsTooLarge = new Coordinates(7, 2);
        assertThrows(InvalidIndexException.class, () -> shipGrid.isCoordinateLegal(outOfBoundsTooLarge));
    }

    @Test
    public void testGetComponentAt() throws Exception {
        Coordinates cabinCoordinate = new Coordinates(1, 2);
        Optional<ShipComponent> cabinComponent = shipGrid.getComponentAt(cabinCoordinate);
        assertTrue(cabinComponent.isPresent());
        assertEquals("CABIN", cabinComponent.get().getName());

        Coordinates emptyCoordinate = new Coordinates(0, 0);
        Optional<ShipComponent> emptyComponent = shipGrid.getComponentAt(emptyCoordinate);
        assertTrue(emptyComponent.isEmpty());

        Coordinates negative = new Coordinates(-1, 2);
        assertThrows(InvalidIndexException.class, () -> shipGrid.getComponentAt(negative));

        Coordinates large = new Coordinates(7, 2);
        assertThrows(InvalidIndexException.class, () -> shipGrid.getComponentAt(large));
    }

    @Test
    public void testCalculateEnginePower() throws Exception {
        assertEquals(1, shipGrid.calculateEnginePower()); //Normal engine

        shipGrid.addAlienAt(new Coordinates(2, 2), AlienColor.BROWN); //Add a Brown alien
        assertEquals(3, shipGrid.calculateEnginePower()); //1 + brown alien bonus
        assertEquals(shipGrid.getEnginePower(), shipGrid.calculateEnginePower());
    }

    @Test
    public void testCalculateFirePower_BaseAndWithPurpleAlienBonus() throws Exception {
        assertEquals(1.0, shipGrid.calculateFirePower());

        shipGrid.addAlienAt(new Coordinates(3, 1), AlienColor.PURPLE); //Add a Purple alien
        assertEquals(3.0, shipGrid.calculateFirePower()); // 1 cannon + 2 bonus
        assertEquals(shipGrid.getFirePower(), shipGrid.calculateFirePower());
    }
    @Test
    public void testCalcShieldProtectedDirections() {
        for (Shield shield : shipGrid.getShields()) {
            shield.activate(); //attivo gli scudi
        }
        ArrayList<Direction> directions = shipGrid.calcShieldProtectedDirections();

        assertTrue(directions.contains(Direction.LEFT));
        assertTrue(directions.contains(Direction.RIGHT));
        assertEquals(2, directions.size());

        for (Shield shield : shipGrid.getShields()) {
            assertFalse(shield.isActive()); //sono disattivati
        }

        assertTrue(shipGrid.calcShieldProtectedDirections().isEmpty()); //lista vuota
    }
    @Test
    public void testCalcCannonProtectedCoordinates_AllDirections() throws Exception {
        Coordinates cannonCoords = new Coordinates(3, 3);

        ArrayList<Integer> topProtected = shipGrid.calcCannonProtectedCoordinates(Direction.TOP);
        assertEquals(1, topProtected.size());
        assertTrue(topProtected.contains(3));

        shipGrid.rotateComponentAt(cannonCoords, RotateDirection.CLOCKWISE, 90);
        shipGrid.rotateComponentAt(cannonCoords, RotateDirection.CLOCKWISE, 90);
        ArrayList<Integer> bottomProtected = shipGrid.calcCannonProtectedCoordinates(Direction.BOTTOM);
        assertEquals(3, bottomProtected.size());
        assertTrue(bottomProtected.contains(2));
        assertTrue(bottomProtected.contains(3));
        assertTrue(bottomProtected.contains(4));

        shipGrid.rotateComponentAt(cannonCoords, RotateDirection.CLOCKWISE, 90);
        ArrayList<Integer> leftProtected = shipGrid.calcCannonProtectedCoordinates(Direction.LEFT);
        assertEquals(3, leftProtected.size());
        assertTrue(leftProtected.contains(2));
        assertTrue(leftProtected.contains(3));
        assertTrue(leftProtected.contains(4));

        shipGrid.rotateComponentAt(cannonCoords, RotateDirection.CLOCKWISE, 90);
        shipGrid.rotateComponentAt(cannonCoords, RotateDirection.CLOCKWISE, 90);
        ArrayList<Integer> rightProtected = shipGrid.calcCannonProtectedCoordinates(Direction.RIGHT);
        assertEquals(3, rightProtected.size());
        assertTrue(rightProtected.contains(2));
        assertTrue(rightProtected.contains(3));
        assertTrue(rightProtected.contains(4));
    }

    @Test
    public void testFillBatteries() throws Exception {
        Battery battery = shipGrid.getBatteries().getFirst();
        battery.consumeOneCharge();
        assertEquals(1, battery.getCurrentCharge());
        shipGrid.fillBatteries();
        for (Battery b : shipGrid.getBatteries()) {
            assertEquals(b.getMaxCharge(), b.getCurrentCharge());
        }
    }

    @Test
    public void testHandleListAdditionAndRemoval() throws Exception {
        Coordinates engineCoordinate = new Coordinates(1, 3);
        Coordinates cannonCoordinate = new Coordinates(3, 3);
        assertFalse(shipGrid.getEngines().isEmpty());
        assertFalse(shipGrid.getCannons().isEmpty());

        ShipComponent engine = shipGrid.removeComponentAt(engineCoordinate);
        ShipComponent cannon = shipGrid.removeComponentAt(cannonCoordinate);
        assertFalse(shipGrid.getEngines().contains(engine));
        assertFalse(shipGrid.getCannons().contains(cannon));

        shipGrid.setComponentAt(engineCoordinate, engine);
        shipGrid.setComponentAt(cannonCoordinate, cannon);
        assertTrue(shipGrid.getEngines().contains(engine));
        assertTrue(shipGrid.getCannons().contains(cannon));
    }

    @Test
    public void testHandleAlienRemoval() throws Exception {
        Coordinates cabinCoordinate = new Coordinates(3, 1);
        shipGrid.addAlienAt(cabinCoordinate, AlienColor.PURPLE);
        assertTrue(shipGrid.isPurpleAlienPresent());

        shipGrid.removeComponentAt(cabinCoordinate);
        assertFalse(shipGrid.isPurpleAlienPresent());
    }

    @Test
    public void testRemoveComponentAt_validCase() throws Exception {
        Coordinates cannonCoordinates = new Coordinates(3, 3);

        Optional<ShipComponent> component = shipGrid.getComponentAt(cannonCoordinates);
        assertTrue(component.isPresent());

        ShipComponent removed = shipGrid.removeComponentAt(cannonCoordinates);
        assertNotNull(removed);
        assertEquals(component.get(), removed);
        assertTrue(shipGrid.getComponentAt(cannonCoordinates).isEmpty());
        assertFalse(shipGrid.getCannons().contains(removed));
    }

    @Test
    public void testRemoveComponentAt_emptyCoordinates() throws Exception {
        Coordinates emptyCoordinates = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeComponentAt(emptyCoordinates));
    }

    @Test
    public void testRemoveComponentAt_outOfBounds() {
        Coordinates invalidCoordinates = new Coordinates(-1, 10);
        assertThrows(InvalidIndexException.class, () -> shipGrid.removeComponentAt(invalidCoordinates));
    }

    @Test
    public void testRemoveComponentAt_solderedComponent() throws Exception {
        Coordinates coordinates = new Coordinates(3, 3);
        ShipComponent cannon = shipGrid.getComponentAt(coordinates).get();
        cannon.setIsSoldered(true);
        assertThrows(SolderedComponentException.class, () -> shipGrid.removeComponentAt(coordinates));
    }

    @Test
    public void testSetComponentAt_validCase() throws Exception {
        Coordinates coordinates = new Coordinates(0, 2);
        Cannon cannon = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        shipGrid.setComponentAt(coordinates, cannon);

        Optional<ShipComponent> result = shipGrid.getComponentAt(coordinates);
        assertTrue(result.isPresent());
        assertEquals(cannon, result.get());
        assertEquals(coordinates, cannon.getCoordinates());
        assertTrue(shipGrid.getCannons().contains(cannon));
    }

    @Test
    public void testSetComponentAt_busyCoordinates() throws Exception {
        Coordinates coordinates = new Coordinates(3, 3);
        Cannon cannon = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        assertThrows(BusyException.class, () -> shipGrid.setComponentAt(coordinates, cannon));
    }

    @Test
    public void testSetComponentAt_invalidCoordinates() {
        Coordinates invalidCoordinates = new Coordinates(-1, 0);
        Cannon cannon = new Cannon(new Side(), new Side(), new Side(), new Side(), false);
        assertThrows(InvalidIndexException.class, () -> shipGrid.setComponentAt(invalidCoordinates, cannon));
    }

    @Test
    public void testSetComponentAt_nullComponent() {
        Coordinates coordinates = new Coordinates(0, 0);
        assertThrows(NullPointerException.class, () -> shipGrid.setComponentAt(coordinates, null));
    }

    @Test
    public void testRotateComponentAt() throws Exception {
        Coordinates validCannonCoords = new Coordinates(3, 3);
        Coordinates emptyCoords = new Coordinates(1, 1);
        Coordinates outOfBoundsCoords = new Coordinates(10, 10);
        Coordinates solderedCoords = new Coordinates(2, 1);

        Optional<ShipComponent> before = shipGrid.getComponentAt(validCannonCoords);
        SideType originalNorth = before.get().getNorth().getType();

        shipGrid.rotateComponentAt(validCannonCoords, RotateDirection.CLOCKWISE, 90); //il nord diventa est
        Optional<ShipComponent> after = shipGrid.getComponentAt(validCannonCoords);
        assertEquals(originalNorth, after.get().getEast().getType());

        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.rotateComponentAt(emptyCoords, RotateDirection.CLOCKWISE, 90));

        ShipComponent solderedCabin = shipGrid.getComponentAt(solderedCoords).get();
        solderedCabin.setIsSoldered(true);
        assertThrows(SolderedComponentException.class, () -> shipGrid.rotateComponentAt(solderedCoords, RotateDirection.CLOCKWISE, 90));
        solderedCabin.setIsSoldered(false);

        assertThrows(InvalidIndexException.class, () -> shipGrid.rotateComponentAt(outOfBoundsCoords, RotateDirection.CLOCKWISE, 90));
    }

    @Test
    public void testInitializeAndGetForbiddenCoordinates() {
        Boolean[][] expectedTrial = {
                {true, true, true, false, true, true, true},
                {true, true, false, false, false, true, true},
                {true, false, false, false, false, false, true},
                {true, false, false, false, false, false, true},
                {true, false, false, true, false, false, true}
        };

        ShipGrid trialShip = new ShipGrid(true);
        ArrayList<ArrayList<Boolean>> trialForbidden = trialShip.getForbiddenCoordinates();
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 7; x++) {
                assertEquals(expectedTrial[y][x], trialForbidden.get(y).get(x));
            }
        }

        Boolean[][] expectedNormal = {
                {true, true, false, true, false, true, true},
                {true, false, false, false, false, false, true},
                {false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false},
                {false, false, false, true, false, false, false}
        };

        ShipGrid normalShip = new ShipGrid(false);
        ArrayList<ArrayList<Boolean>> normalForbidden = normalShip.getForbiddenCoordinates();
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 7; x++) {
                assertEquals(expectedNormal[y][x], normalForbidden.get(y).get(x));
            }
        }
    }

}