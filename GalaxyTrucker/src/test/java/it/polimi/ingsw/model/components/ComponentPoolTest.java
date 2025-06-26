package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class ComponentPoolTest {

    ComponentPool pool;

    @BeforeEach
    public void SetUp() {
        pool = new ComponentPool(new ArrayList<>(), new ArrayList<>());
    }

    @Test
    public void testComponentLoadTiles(){
        List<ShipComponent> coveredTiles = pool.getCoveredTiles();
        assertNotNull(coveredTiles);
        assertFalse(coveredTiles.isEmpty());

        for(ShipComponent component : coveredTiles){
            assertNotNull(component);
            assertNotNull(component.getId());
            assertNotNull(component.getName());
        }
    }

    @Test
    public void testUncoveredTiles() throws EmptyComponentPoolException {
        int before = pool.getCoveredTiles().size();
        ShipComponent component = pool.uncoverCoveredComponent();
        assertNotNull(component);
        assertEquals(before - 1, pool.getCoveredTiles().size());
        assertFalse(pool.getUncoveredTiles().contains(component));
    }


    @Test
    public void testUncoverFromEmptyPoolThrows(){
        pool.setCoveredTiles(new ArrayList<>());
        assertThrows(EmptyComponentPoolException.class, () -> pool.uncoverCoveredComponent());
    }

    @Test
    public void testRemoveUncoveredTilesById() throws Exception {
        ShipComponent newComp = pool.uncoverCoveredComponent();
        pool.addUncoveredTile(newComp);
        List<ShipComponent> uncovered = pool.getUncoveredTiles();
        assertTrue(uncovered.contains(newComp));

        int id = Integer.parseInt(newComp.getId());
        ShipComponent removed = pool.removeUncoveredComponent(id);
        assertSame(newComp, removed);
        assertFalse(pool.getUncoveredTiles().contains(newComp));
        assertThrows(InvalidIndexException.class, () -> pool.removeUncoveredComponent(id));
    }

    @Test
    public void testRemoveUncoveredTileByErrorId_ShouldBeError() throws Exception {
        assertThrows(InvalidIndexException.class, () -> pool.removeUncoveredComponent(9999));
    }

    @Test
    public void testRemoveCoveredComponent() {
        List<ShipComponent> coveredTiles = pool.getCoveredTiles();
        ShipComponent component = coveredTiles.getFirst();
        assertDoesNotThrow(()-> pool.removeCoveredComponent(component));
        assertFalse(pool.getCoveredTiles().contains(component));
        assertThrows(NoSuchElementException.class, ()-> pool.removeCoveredComponent(component));
    }
}









