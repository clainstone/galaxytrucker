package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.components.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Optional;

public class ShipGridTest {
    ShipGrid shipGrid;

    @BeforeEach
    public void setUp() {
        shipGrid = new ShipGrid();
    }

    @Test
    public void GetSetConfiguration(){
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
        assertNotNull(configuration);
        assertEquals(5, configuration.size());
        assertEquals(7, configuration.getFirst().size());
    }

    @Test
    public void isCoordinatesValid(){
        Coordinates coordinates = new Coordinates(3, 2);
        try {
            assertFalse(shipGrid.isCoordinateLegal(coordinates));
        } catch (InvalidIndexException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testExceptionComponentAt() throws InvalidIndexException, BusyException {
        ShipComponent component1 = mock(Engine.class);
        ShipComponent component2 = mock(Engine.class);

        Coordinates coordinates1 = new Coordinates(3, 2);
        Coordinates coordinates2 = new Coordinates(-1, 9);

        shipGrid.setComponentAt(coordinates1, component1);
        assertThrows(BusyException.class, () -> shipGrid.setComponentAt(coordinates1, component2));
        assertThrows(InvalidIndexException.class, () -> shipGrid.setComponentAt(coordinates2, component1));
    }
/*
    @Test
    public void testGetComponents() throws Exception {
        Cabin cabin = mock(Cabin.class);
        when(cabin.getLoadType()).thenReturn(LoadType.HUMAN);
        shipGrid.setComponentAt(new Coordinates(2,2), cabin);
        assertEquals(Optional.of(cabin), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getCabins().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));
        assertEquals(Optional.empty(), shipGrid.getComponentAt(new Coordinates(2,2)));

        CargoBay cargoBay = mock(CargoBay.class);
        when(cargoBay.getLoadType()).thenReturn(LoadType.GOODS);
        shipGrid.setComponentAt(new Coordinates(2,2), cargoBay);
        assertEquals(Optional.of(cargoBay), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getCargoBays().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));

        Battery battery = mock(Battery.class);
        when(battery.getLoadType()).thenReturn(LoadType.BATTERY);
        shipGrid.setComponentAt(new Coordinates(2,2), battery);
        assertEquals(Optional.of(battery), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getBatteriesContainer().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));

        Engine engine = mock(Engine.class);
        when(engine.getLoadType()).thenReturn(LoadType.ENGINE);
        shipGrid.setComponentAt(new Coordinates(2,2), engine);
        assertEquals(Optional.of(engine), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getEngines().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));

        Shield shield = mock(Shield.class);
        when(shield.getLoadType()).thenReturn(LoadType.SHIELD);
        shipGrid.setComponentAt(new Coordinates(2,2), shield);
        assertEquals(Optional.of(shield), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getShields().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));

        Cannon cannon = mock(Cannon.class);
        when(cannon.getLoadType()).thenReturn(LoadType.CANNON);
        shipGrid.setComponentAt(new Coordinates(2,2), cannon);
        assertEquals(Optional.of(cannon), shipGrid.getComponentAt(new Coordinates(2,2)));
        assertEquals(1, shipGrid.getCannons().size());
        shipGrid.removeComponentAt(new Coordinates(2,2));
    }


 */
    @Test
    public void testRemoveComponentAt() throws Exception {
        Coordinates coordinates = new Coordinates();
        assertThrows(EmptyCoordinatesException.class, () -> shipGrid.removeComponentAt(coordinates));
        Cabin cabin = new Cabin();
        cabin.setLoadType(LoadType.HUMAN);
        Coordinates coordinates2 = new Coordinates(3,2);
        shipGrid.setComponentAt(coordinates2,cabin);
        cabin.setIsSoldered(true);
        assertThrows(SolderedComponentException.class, () -> shipGrid.removeComponentAt(coordinates2));

    }

    @Test
    public void testRotateComponent() throws Exception {
        Engine engine = new Engine();
        engine.setLoadType(LoadType.ENGINE);
        Coordinates coordinates = new Coordinates(2,2);

        shipGrid.setComponentAt(coordinates, engine);
        shipGrid.rotateComponentAt(coordinates, RotateDirection.CLOCKWISE, 90); //Metodo rotate gia' testato in ShipComponent

        engine.setIsSoldered(true);
        assertThrows(SolderedComponentException.class, () -> shipGrid.rotateComponentAt(coordinates, RotateDirection.CLOCKWISE, 90));
    }

    @Test
    public void testInitializeGetForbiddenCoordinates(){
        assertNotNull(shipGrid.getForbiddenCoordinates());
        assertEquals(5, shipGrid.getForbiddenCoordinates().size());
    }

    @Test
    public void testDirectionComponent() throws Exception {
        Engine center = new Engine();
        Engine north = new Engine();
        Engine south = new Engine();
        Engine west = new Engine();
        Engine east = new Engine();

        center.setLoadType(LoadType.ENGINE);
        north.setLoadType(LoadType.ENGINE);
        south.setLoadType(LoadType.ENGINE);
        west.setLoadType(LoadType.ENGINE);
        east.setLoadType(LoadType.ENGINE);

        shipGrid.setComponentAt(new Coordinates(2,2), center);
        shipGrid.setComponentAt(new Coordinates(2,1), north);
        shipGrid.setComponentAt(new Coordinates(2,3), south);
        shipGrid.setComponentAt(new Coordinates(1,2), west);
        shipGrid.setComponentAt(new Coordinates(3,2), east);


        assertEquals(Optional.of(north), shipGrid.getNorthComponent(center));
        assertEquals(Optional.of(south), shipGrid.getSouthComponent(center));
        assertEquals(Optional.of(west), shipGrid.getWestComponent(center));
        assertEquals(Optional.of(east), shipGrid.getEastComponent(center));

    }
}
