package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Player.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class ComponentPoolTest {

    ComponentPool pool;

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Test removeUncoveredComponent by component.
     */
    @Test
    public void testRemoveUncoveredComponentByComponent() throws Exception {
        ShipComponent comp = pool.uncoverCoveredComponent();
        pool.addUncoveredTile(comp);

        assertTrue(pool.getUncoveredTiles().contains(comp));
        pool.removeUncoveredComponent(comp);
        assertFalse(pool.getUncoveredTiles().contains(comp));
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> pool.removeUncoveredComponent(comp));
        assertNotNull(ex);
    }

    /**
     * Test removeAndGetStarterCabin returns correct cabin or throws if not found.
     */
    @Test
    public void testRemoveAndGetStarterCabin() throws Exception {
        Cabin redCabin = new Cabin(new Side(), new Side(), new Side(), new Side(), true);
        Field starterColorField = Cabin.class.getDeclaredField("starterColor");
        starterColorField.setAccessible(true);
        starterColorField.set(redCabin, RocketColor.RED);

        Cabin blueCabin = new Cabin(new Side(), new Side(), new Side(), new Side(), true);
        starterColorField.set(blueCabin, RocketColor.BLUE);

        ArrayList<ShipComponent> list = new ArrayList<>();
        list.add(redCabin);
        list.add(blueCabin);

        Field starterField = ComponentPool.class.getDeclaredField("starterCabins");
        starterField.setAccessible(true);
        starterField.set(pool, list);

        ShipComponent removed = pool.removeAndGetStarterCabin(RocketColor.RED);
        assertSame(redCabin, removed);

        assertThrows(RuntimeException.class, () -> pool.removeAndGetStarterCabin(RocketColor.GREEN));
    }

    @BeforeEach
    void SetUp() {
        pool = new ComponentPool(new ArrayList<>(), new ArrayList<>());
        assertFalse(pool.isCustomModeEnabled());
    }

    /**
     * Test covered tiles loaded.
     */
    @Test
    void testComponentLoadTiles() {
        List<ShipComponent> coveredTiles = pool.getCoveredTiles();
        assertNotNull(coveredTiles);
        assertFalse(coveredTiles.isEmpty());

        for (ShipComponent component : coveredTiles) {
            assertNotNull(component);
            assertNotNull(component.getId());
            assertNotNull(component.getName());
        }
    }

    /**
     * Test removeUnCoveredComponent by id.
     */
    @Test
    void testRemoveUncoveredId() throws Exception {
        ShipComponent newComp = pool.uncoverCoveredComponent();
        pool.addUncoveredTile(newComp);
        List<ShipComponent> uncovered = pool.getUncoveredTiles();
        assertTrue(uncovered.contains(newComp));

        int id = Integer.parseInt(newComp.getId());
        ShipComponent removed = pool.removeUncoveredComponent(id);
        assertSame(newComp, removed);
        assertFalse(pool.getUncoveredTiles().contains(newComp));
        assertThrows(InvalidIndexException.class, () -> pool.removeUncoveredComponent(id));
        ShipComponent comp = pool.getCoveredTiles().getFirst();
        pool.removeCoveredComponent(comp);
        assertThrows(NoSuchElementException.class, () -> pool.removeCoveredComponent(comp));
    }

    @Test
    void testRemoveUncoveredTileError() throws Exception {
        assertThrows(InvalidIndexException.class, () -> pool.removeUncoveredComponent(9999));
    }

    /**
     * Test clone produces a deep copy.
     */
    @Test
    void testClone() {
        ComponentPool copy = pool.clone();
        assertNotSame(pool, copy);
        assertEquals(pool.getCoveredTiles().size(), copy.getCoveredTiles().size());
    }
}









