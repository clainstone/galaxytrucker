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

    ComponentPool componentPool;

    @BeforeEach
    public void SetUp() {
        componentPool = new ComponentPool(new ArrayList<>(), new ArrayList<>());
    }

    @Test
    public void testComponentLoadTiles(){
        List<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
        assertNotNull(coveredTiles);
        assertFalse(coveredTiles.isEmpty());

        for(ShipComponent component : coveredTiles){
            assertNotNull(component);
            assertNotNull(component.getId());
            assertNotNull(component.getName());
        }
    }

    @Test
    public void testUncoveredCoveredTiles() throws EmptyComponentPoolException {
        ShipComponent component = componentPool.uncoverCoveredComponent();
        assertNotNull(component);
        assertTrue(componentPool.getUncoveredTiles().contains(component));
    }


    @Test
    public void testUncoverFromEmptyPoolThrows(){
        ComponentPool emptyPool = new ComponentPool();
        emptyPool.setCoveredTiles(new ArrayList<>());
        assertThrows(EmptyComponentPoolException.class, emptyPool::uncoverCoveredComponent);
    }

    @Test
    public void testRemoveUncoveredTilesById() throws EmptyComponentPoolException {
        ShipComponent component = componentPool.uncoverCoveredComponent();
        int componentId = Integer.parseInt(component.getId());

        assertDoesNotThrow(()-> componentPool.removeUncoveredComponent(componentId));
        assertFalse(componentPool.getCoveredTiles().contains(component));
        assertThrows(InvalidIndexException.class, ()-> componentPool.removeUncoveredComponent(componentId));
    }

    @Test
    public void testRemoveUncoveredTilesByObject() throws EmptyComponentPoolException {
        ShipComponent component = componentPool.uncoverCoveredComponent();
        assertDoesNotThrow(()-> componentPool.removeUncoveredComponent(component));
        assertFalse(componentPool.getCoveredTiles().contains(component));
        assertThrows(NoSuchElementException.class, ()-> componentPool.removeUncoveredComponent(component));
    }

    @Test
    public void testRemoveCoveredComponent() {
        List<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
        ShipComponent component = coveredTiles.getFirst();
        assertDoesNotThrow(()-> componentPool.removeCoveredComponent(component));
        assertFalse(componentPool.getCoveredTiles().contains(component));
        assertThrows(NoSuchElementException.class, ()-> componentPool.removeCoveredComponent(component));
    }
}









