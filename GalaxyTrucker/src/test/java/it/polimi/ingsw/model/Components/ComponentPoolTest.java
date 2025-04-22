package it.polimi.ingsw.model.Components;

import org.junit.jupiter.api.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ComponentPoolTest {

    ComponentPool componentPool;

    @BeforeEach
    public void SetUp() {
        componentPool = new ComponentPool();
    }

    @Test
    public void testComponentLoadTiles(){
        List<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
        assertNotNull(coveredTiles);
        assertFalse(coveredTiles.isEmpty());

        for(ShipComponent component : coveredTiles){
            assertNotNull(component);
        }
    }

    @Test
    public void testUncoveredCoveredTiles(){
        ShipComponent component = componentPool.uncoverCoveredComponent();
        assertNotNull(component);
        assertTrue(componentPool.getCoveredTiles().contains(component));
    }
}
