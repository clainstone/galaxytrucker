package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.components.RotateDirection;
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

        InputStream resource = getClass().getClassLoader().getResourceAsStream("shipGrid/test_ship/test_grid.json");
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

    @Test
    public void testDirectionalComponentAccess() throws Exception {
        ShipComponent cannon = shipGrid.getComponentAt(new Coordinates(3, 3)).orElseThrow();

        Optional<ShipComponent> north = shipGrid.getNorthComponent(cannon);
        assertTrue(north.isPresent()); // nella valid ship e presente
        assertEquals(3, north.get().getCoordinates().getX());
        assertEquals(2, north.get().getCoordinates().getY());

        Optional<ShipComponent> south = shipGrid.getSouthComponent(cannon);
        assertTrue(south.isEmpty()); // nella valid ship e vuota

        Optional<ShipComponent> east = shipGrid.getEastComponent(cannon);
        assertTrue(east.isPresent()); // nella valid ship e presente
        assertEquals(4, east.get().getCoordinates().getX());

        Optional<ShipComponent> west = shipGrid.getWestComponent(cannon);
        assertTrue(west.isPresent()); // nella valid ship e presente
        assertEquals(2, west.get().getCoordinates().getX());

        ShipComponent topEdge = shipGrid.getComponentAt(new Coordinates(2, 0)).orElse(null);
        ShipComponent leftEdge = shipGrid.getComponentAt(new Coordinates(0, 2)).orElse(null);
        ShipComponent bottomEdge = shipGrid.getComponentAt(new Coordinates(3, 4)).orElse(null);
        ShipComponent rightEdge = shipGrid.getComponentAt(new Coordinates(6, 2)).orElse(null);

        if (topEdge != null) assertThrows(OutOfBoundException.class, () -> shipGrid.getNorthComponent(topEdge));
        if (leftEdge != null) assertThrows(OutOfBoundException.class, () -> shipGrid.getWestComponent(leftEdge));
        if (bottomEdge != null) assertThrows(OutOfBoundException.class, () -> shipGrid.getSouthComponent(bottomEdge));
        if (rightEdge != null) assertThrows(OutOfBoundException.class, () -> shipGrid.getEastComponent(rightEdge));
    }

    @Test
    public void testNotAdjacentToBorders() throws Exception {
        ShipComponent center = shipGrid.getComponentAt(new Coordinates(3, 2)).orElse(null);
        assertNotNull(center);
        assertTrue(shipGrid.notAdjacentToNorthBorder(center));
        assertTrue(shipGrid.notAdjacentToSouthBorder(center));
        assertTrue(shipGrid.notAdjacentToEastBorder(center));
        assertTrue(shipGrid.notAdjacentToWestBorder(center));

        ShipComponent northEdge = shipGrid.getComponentAt(new Coordinates(2, 0)).orElse(null);
        ShipComponent southEdge = shipGrid.getComponentAt(new Coordinates(3, 4)).orElse(null);
        ShipComponent westEdge = shipGrid.getComponentAt(new Coordinates(0, 2)).orElse(null);
        ShipComponent eastEdge = shipGrid.getComponentAt(new Coordinates(6, 2)).orElse(null);

        if (northEdge != null) assertFalse(shipGrid.notAdjacentToNorthBorder(northEdge));
        if (southEdge != null) assertFalse(shipGrid.notAdjacentToSouthBorder(southEdge));
        if (westEdge != null) assertFalse(shipGrid.notAdjacentToWestBorder(westEdge));
        if (eastEdge != null) assertFalse(shipGrid.notAdjacentToEastBorder(eastEdge));
    }

    @Test
    public void testAddHumanAt_AllCases() throws Exception {
        Coordinates starterCabin = new Coordinates(1, 2);
        shipGrid.addHumanAt(starterCabin);
        assertEquals(1, shipGrid.getNumOfHumans());
        shipGrid.addHumanAt(starterCabin);
        assertEquals(2, shipGrid.getNumOfHumans());
        assertThrows(CollectionSizeLimitExceeded.class, () -> shipGrid.addHumanAt(starterCabin));

        Coordinates empty = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.addHumanAt(empty));

        Coordinates cannonCoordinate = new Coordinates(3, 3);
        assertThrows(InvalidIndexException.class, () -> shipGrid.addHumanAt(cannonCoordinate));
    }

    @Test
    public void testAddAlienAt_AllCases() throws Exception {
        Coordinates validCabin = new Coordinates(2, 2);
        Coordinates invalidCabin = new Coordinates(1, 2);
        shipGrid.addAlienAt(validCabin, AlienColor.BROWN);
        assertTrue(shipGrid.isBrownAlienPresent());

        assertThrows(InvalidIndexException.class, () -> shipGrid.addAlienAt(invalidCabin, AlienColor.BROWN)); //cabina starter
        assertThrows(InvalidIndexException.class, () -> shipGrid.addAlienAt(validCabin, AlienColor.PURPLE)); //cabina per alieno marrone
        Coordinates empty = new Coordinates(0, 0);
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.addAlienAt(empty, AlienColor.BROWN));

        Coordinates cannonCoordinate = new Coordinates(3, 3);
        assertThrows(InvalidIndexException.class, () -> shipGrid.addAlienAt(cannonCoordinate, AlienColor.BROWN)); //cannone

        shipGrid.removeCrewMember(validCabin);
        shipGrid.addHumanAt(validCabin);
        shipGrid.addHumanAt(validCabin);
        assertThrows(CollectionSizeLimitExceeded.class, () -> shipGrid.addAlienAt(validCabin, AlienColor.BROWN));
    }

    @Test
    public void testRemoveCrewMember_AllCases() throws Exception {
        Coordinates normalCabin = new Coordinates(2, 2);
        Coordinates emptyCoordinate = new Coordinates(0, 0);
        Coordinates cannonCoordinate = new Coordinates(3, 3);

        shipGrid.addHumanAt(normalCabin);
        assertEquals(1, shipGrid.getNumOfHumans());
        shipGrid.removeCrewMember(normalCabin);
        assertEquals(0, shipGrid.getNumOfHumans());

        shipGrid.addAlienAt(normalCabin, AlienColor.BROWN);
        assertTrue(shipGrid.isBrownAlienPresent());
        shipGrid.removeCrewMember(normalCabin);
        assertFalse(shipGrid.isBrownAlienPresent());

        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeCrewMember(emptyCoordinate));
        assertThrows(InvalidIndexException.class, () -> shipGrid.removeCrewMember(cannonCoordinate));
        assertThrows(NotFoundException.class, () -> shipGrid.removeCrewMember(normalCabin));
    }

    @Test
    public void testAddGoodAt() throws Exception {
        Coordinates cargoBayCoordinates = new Coordinates(2, 1);
        Goods validGoodBlue = new Goods(GoodsColor.BLUE);
        Goods validGoodGreen = new Goods(GoodsColor.GREEN);
        Goods validGoodYellow = new Goods(GoodsColor.YELLOW);
        Goods extraGoodYellow = new Goods(GoodsColor.YELLOW);
        Goods invalidGoodRed = new Goods(GoodsColor.RED);
        Coordinates alienModule = new Coordinates(3, 1);
        Coordinates empty = new Coordinates(0, 0);

        shipGrid.addGoodAt(cargoBayCoordinates, validGoodBlue);
        shipGrid.addGoodAt(cargoBayCoordinates, validGoodGreen);
        shipGrid.addGoodAt(cargoBayCoordinates, validGoodYellow);
        CargoBay bay = (CargoBay) shipGrid.getComponentAt(cargoBayCoordinates).get();
        assertEquals(3, bay.getGoods().size());

        assertThrows(BusyException.class, () -> shipGrid.addGoodAt(cargoBayCoordinates, extraGoodYellow));
        assertThrows(InvalidIndexException.class, () -> shipGrid.addGoodAt(cargoBayCoordinates, invalidGoodRed));
        assertThrows(InvalidIndexException.class, () -> shipGrid.addGoodAt(alienModule, validGoodBlue));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.addGoodAt(empty, validGoodBlue));
    }

    @Test
    public void testRemoveGoodAt() throws Exception {
        Coordinates cargoBayCoordinate = new Coordinates(2, 1);
        Coordinates notCargo = new Coordinates(3, 1);
        Coordinates empty = new Coordinates(0, 0);
        Goods goodBlue = new Goods(GoodsColor.BLUE);
        Goods goodGreen = new Goods(GoodsColor.GREEN);

        shipGrid.addGoodAt(cargoBayCoordinate, goodBlue);
        shipGrid.addGoodAt(cargoBayCoordinate, goodGreen);

        assertEquals(goodBlue, shipGrid.removeGoodAt(cargoBayCoordinate, 0));
        CargoBay bay = (CargoBay) shipGrid.getComponentAt(cargoBayCoordinate).get();
        assertEquals(1, bay.getGoods().size());
        assertEquals(goodGreen, bay.getGoods().get(0));

        assertThrows(InvalidIndexException.class, () -> shipGrid.removeGoodAt(cargoBayCoordinate, 2));
        assertThrows(InvalidIndexException.class, () -> shipGrid.removeGoodAt(notCargo, 0));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeGoodAt(empty, 0));
    }

    @Test
    public void testRemoveBatterChargeAt() throws Exception {
        Coordinates batteryCoordinates = new Coordinates(2, 3);
        Coordinates notBattery = new Coordinates(3, 3);
        Coordinates empty = new Coordinates(0, 0);
        Battery battery = (Battery) shipGrid.getComponentAt(batteryCoordinates).orElseThrow();
        int initialCharge = battery.getCurrentCharge();
        shipGrid.removeBatterChargeAt(batteryCoordinates);
        assertEquals(initialCharge - 1, battery.getCurrentCharge());

        while (battery.hasCharge()) {
            shipGrid.removeBatterChargeAt(batteryCoordinates);
        }
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeBatterChargeAt(batteryCoordinates));
        assertThrows(InvalidIndexException.class, () -> shipGrid.removeBatterChargeAt(notBattery));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeBatterChargeAt(empty));
    }

    @Test
    public void testActivateCannon() throws Exception {
        Coordinates cannonCoords = new Coordinates(0, 2);
        Coordinates batteryCoords = new Coordinates(2, 3);
        Coordinates notCannon = new Coordinates(3, 1);
        Coordinates empty = new Coordinates(0, 0);
        Cannon doubleCannon = new Cannon(new Side(SideType.CANNON_HEAD), new Side(), new Side(), new Side(), true);
        shipGrid.setComponentAt(cannonCoords, doubleCannon);
        Battery battery = (Battery) shipGrid.getComponentAt(batteryCoords).orElseThrow();
        int initialCharge = battery.getCurrentCharge();

        shipGrid.activateCannon(cannonCoords, batteryCoords);
        assertTrue(doubleCannon.getIsActive());
        assertEquals(initialCharge - 1, battery.getCurrentCharge());
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateCannon(cannonCoords, batteryCoords)); //gia attivo

        doubleCannon.deactivate();
        while (battery.hasCharge()) {
            battery.consumeOneCharge();
        }
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateCannon(cannonCoords, batteryCoords));
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateCannon(notCannon, batteryCoords));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.activateCannon(empty, batteryCoords));
    }

    @Test
    public void testActivateEngine() throws Exception {
        Coordinates engineCoords = new Coordinates(0, 2);
        Coordinates batteryCoords = new Coordinates(2, 3);
        Coordinates notEngine = new Coordinates(3, 1);
        Coordinates empty = new Coordinates(0, 0);

        Engine doubleEngine = new Engine(new Side(), new Side(), new Side(), new Side(), true);
        shipGrid.setComponentAt(engineCoords, doubleEngine);
        Battery battery = (Battery) shipGrid.getComponentAt(batteryCoords).orElseThrow();
        int initialCharge = battery.getCurrentCharge();

        shipGrid.activateEngine(engineCoords, batteryCoords);
        assertTrue(doubleEngine.getIsActive());
        assertEquals(initialCharge - 1, battery.getCurrentCharge());
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateEngine(engineCoords, batteryCoords));

        doubleEngine.deactivate();
        while (battery.hasCharge()) {
            battery.consumeOneCharge();
        }
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateEngine(engineCoords, batteryCoords));
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateEngine(notEngine, batteryCoords));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.activateEngine(empty, batteryCoords));
    }

    @Test
    public void testActivateShield() throws Exception {
        Coordinates shieldCoords = new Coordinates(0, 2);
        Coordinates batteryCoords = new Coordinates(2, 3);
        Coordinates notShield = new Coordinates(3, 1);
        Coordinates empty = new Coordinates(0, 0);

        Shield shield = new Shield(new Side(), new Side(), new Side(), new Side());
        ArrayList<Direction> directions = new ArrayList<>();
        directions.add(Direction.TOP);
        directions.add(Direction.RIGHT);
        shield.setProtectedDirections(directions);
        shipGrid.setComponentAt(shieldCoords, shield);
        Battery battery = (Battery) shipGrid.getComponentAt(batteryCoords).orElseThrow();
        int initialCharge = battery.getCurrentCharge();

        shipGrid.activateShield(shieldCoords, batteryCoords);
        assertTrue(shield.isActive());
        assertEquals(initialCharge - 1, battery.getCurrentCharge());
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateShield(shieldCoords, batteryCoords));

        shield.deactivate();
        while (battery.hasCharge()) {
            battery.consumeOneCharge();
        }
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateShield(shieldCoords, batteryCoords));
        assertThrows(InvalidIndexException.class, () -> shipGrid.activateShield(notShield, batteryCoords));
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.activateShield(empty, batteryCoords));
    }

    @Test
    public void testIsHitShotTop() throws Exception {
        Coordinates hit = shipGrid.isHitShot(Direction.TOP, 3); //colpisce cabin
        assertNotNull(hit);
        assertEquals(3, hit.getX());
        assertEquals(1, hit.getY());
    }

    @Test
    public void testIsHitShotBottom() throws Exception {
        Coordinates hit = shipGrid.isHitShot(Direction.BOTTOM, 2); //colpisce battery
        assertNotNull(hit);
        assertEquals(2, hit.getX());
        assertEquals(3, hit.getY());
    }

    @Test
    public void testIsHitShotLeft() throws Exception {
        Coordinates hit = shipGrid.isHitShot(Direction.LEFT, 3); //colpisce engine
        assertNotNull(hit);
        assertEquals(1, hit.getX());
        assertEquals(3, hit.getY());
    }

    @Test
    public void testIsHitShotRight() throws Exception {
        Coordinates hit = shipGrid.isHitShot(Direction.RIGHT, 1); //colpisce alienModule
        assertNotNull(hit);
        assertEquals(4, hit.getX());
        assertEquals(1, hit.getY());
    }

    @Test
    public void testIsHitShotInvalidCoordinates() throws Exception {
        assertNull(shipGrid.isHitShot(Direction.TOP, 10));   // fuori colonna
        assertNull(shipGrid.isHitShot(Direction.LEFT, -1));  // fuori riga
    }

    @Test
    public void testIsConnectedToModulePurple() throws Exception {
        Coordinates cabinCoords = new Coordinates(3, 1); //Purple Alien
        Cabin cabin = (Cabin) shipGrid.getComponentAt(cabinCoords).orElseThrow();
        assertTrue(shipGrid.isConnectedToModule(cabin, AlienColor.PURPLE));
    }

    @Test
    public void testIsConnectedToModuleBrown() throws Exception {
        Coordinates cabinCoords = new Coordinates(2, 2); //Brown Alien
        Cabin cabin = (Cabin) shipGrid.getComponentAt(cabinCoords).orElseThrow();
        assertTrue(shipGrid.isConnectedToModule(cabin, AlienColor.BROWN));
    }

    @Test
    public void testIsConnectedToModuleWrongColor() throws Exception {
        Coordinates cabinCoords = new Coordinates(2, 2); //Colore sbagliato
        Cabin cabin = (Cabin) shipGrid.getComponentAt(cabinCoords).orElseThrow();
        assertFalse(shipGrid.isConnectedToModule(cabin, AlienColor.PURPLE));
    }

    @Test
    public void testIsConnectedToModuleNoAlienAdjacent() throws Exception {
        Coordinates starterCabinCoords = new Coordinates(1, 2); //Non ha alienModule connessi
        Cabin starterCabin = (Cabin) shipGrid.getComponentAt(starterCabinCoords).orElseThrow();
        assertFalse(shipGrid.isConnectedToModule(starterCabin, AlienColor.PURPLE));
    }

    @Test
    public void testGetNumOfBatteries() throws Exception {
        Coordinates batteryCoords = new Coordinates(2, 3);
        Battery battery = (Battery) shipGrid.getComponentAt(batteryCoords).orElseThrow();
        int initialCharge = battery.getCurrentCharge();
        assertEquals(initialCharge, shipGrid.getNumOfBatteries());

        shipGrid.removeBatterChargeAt(batteryCoords);
        assertEquals(initialCharge - 1, shipGrid.getNumOfBatteries());

        while (battery.hasCharge()) {
            shipGrid.removeBatterChargeAt(batteryCoords);
        }
        assertEquals(0, shipGrid.getNumOfBatteries());
    }

    @Test
    public void testGetMostValuableGoods() throws Exception {
        Coordinates normalCargoCoords = new Coordinates(2, 1);
        Coordinates specialCargoCoords = new Coordinates(5, 0);
        CargoBay specialCargo = new CargoBay(new Side(), new Side(), new Side(), new Side(), CargoHoldType.SPECIAL, 2);
        shipGrid.setComponentAt(specialCargoCoords, specialCargo);

        shipGrid.addGoodAt(normalCargoCoords, new Goods(GoodsColor.BLUE));
        shipGrid.addGoodAt(normalCargoCoords, new Goods(GoodsColor.GREEN));
        shipGrid.addGoodAt(normalCargoCoords,  new Goods(GoodsColor.YELLOW));
        shipGrid.addGoodAt(specialCargoCoords, new Goods(GoodsColor.RED));

        ArrayList<Goods> goods = shipGrid.getMostValuableGoods();
        assertEquals(4, goods.size());
        assertEquals(GoodsColor.RED, goods.get(0).getColor());
        assertEquals(GoodsColor.YELLOW, goods.get(1).getColor());
        assertEquals(GoodsColor.GREEN, goods.get(2).getColor());
        assertEquals(GoodsColor.BLUE, goods.get(3).getColor());
    }

    @Test
    public void testRemoveAllGoods() throws Exception {
        Coordinates cargoCoords = new Coordinates(2, 1);
        Coordinates specialCargoCoords = new Coordinates(5, 0);
        CargoBay specialCargo = new CargoBay(new Side(), new Side(), new Side(), new Side(), CargoHoldType.SPECIAL, 2);
        shipGrid.setComponentAt(specialCargoCoords, specialCargo);

        shipGrid.addGoodAt(cargoCoords, new Goods(GoodsColor.BLUE));
        shipGrid.addGoodAt(cargoCoords, new Goods(GoodsColor.GREEN));
        shipGrid.addGoodAt(specialCargoCoords, new Goods(GoodsColor.RED));

        for (CargoBay bay : shipGrid.getCargoBayes()) {
            assertFalse(bay.getGoods().isEmpty());
        }

        shipGrid.removeAllGoods();

        for (CargoBay bay : shipGrid.getCargoBayes()) {
            assertTrue(bay.getGoods().isEmpty());
        }
    }

    @Test
    public void testRemoveAllBatteries() {
        for (Battery battery : shipGrid.getBatteries()) {
            assertTrue(battery.getCurrentCharge() > 0);
        }

        shipGrid.removeAllBatteries();

        for (Battery battery : shipGrid.getBatteries()) {
            assertEquals(0, battery.getCurrentCharge());
        }
    }

    @Test
    public void testRemoveAllCrewMembers() throws Exception {
        Coordinates starterCabin = new Coordinates(1, 2);
        Coordinates normalCabin = new Coordinates(2, 2);
        Coordinates alienCabin = new Coordinates(3, 1);

        shipGrid.addHumanAt(starterCabin);
        shipGrid.addHumanAt(starterCabin);
        shipGrid.addAlienAt(normalCabin, AlienColor.BROWN);
        shipGrid.addAlienAt(alienCabin, AlienColor.PURPLE);

        int totalBefore = shipGrid.getNumOfCrewMembers();
        assertEquals(4, totalBefore);
        assertTrue(shipGrid.isBrownAlienPresent());
        assertTrue(shipGrid.isPurpleAlienPresent());
        shipGrid.removeAllCrewMembers();

        for (Cabin cabin : shipGrid.getCabins()) {
            assertTrue(cabin.getCrewMembers().isEmpty());
        }
        assertFalse(shipGrid.isBrownAlienPresent());
        assertFalse(shipGrid.isPurpleAlienPresent());
    }

    @Test
    public void testGetCommunicatingCabins() throws Exception {
        Coordinates starterCabinCoords = new Coordinates(1, 2);  // ID 4
        Cabin starterCabin = (Cabin) shipGrid.getComponentAt(starterCabinCoords).orElseThrow();
        Coordinates connectedCabinCoords = new Coordinates(2, 2); // ID 5
        Cabin connectedCabin = (Cabin) shipGrid.getComponentAt(connectedCabinCoords).orElseThrow();
        Coordinates isolatedCabinCoords = new Coordinates(3, 1);  // ID 2
        Cabin isolatedCabin = (Cabin) shipGrid.getComponentAt(isolatedCabinCoords).orElseThrow();

        ArrayList<Cabin> communicatingCabins = shipGrid.getCommunicatingCabins();
        assertEquals(2, communicatingCabins.size());

        assertEquals(communicatingCabins.getFirst(), starterCabin);
        assertEquals(communicatingCabins.getLast(), connectedCabin);
        assertFalse(communicatingCabins.contains(isolatedCabin));
    }

}