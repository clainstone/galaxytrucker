package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.*;

import java.util.List;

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
/*
    @Test
    public void testUncoveredCoveredTiles(){
        ShipComponent component = componentPool.uncoverCoveredComponent();
        assertNotNull(component);
        assertTrue(componentPool.getUncoveredTiles().contains(component));
    }


    @Test
    public void testComponentsCreation(){
        ArrayList<ShipComponent> componentPools = new ArrayList<>();
        ArrayList<ShipComponent> componentPools1 = new ArrayList<>();
        ComponentPool componentPool = new ComponentPool(componentPools, componentPools1);
        for(ShipComponent component : componentPool.getCoveredTiles()){
            System.out.println(component.toString() + "   "+ component.getId());
        }
    }

    public Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(new File(dir).listFiles())
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    @Test
    public void TestuncvoerCoveredComponent(){
        ComponentPool pool = new ComponentPool();
        ShipComponent component = pool.uncoverCoveredComponent();
        Assert.assertEquals(155, pool.getCoveredTiles().size());
        Assert.assertEquals(1, pool.getUncoveredTiles().size());
        System.out.println(component.toString() + "   "+ component.getId());
        pool.setCoveredTiles(new ArrayList<>());
        Assert.assertThrows("There are not enough covered tiles to uncover", EmptyComponentPoolException.class, ()->pool.uncoverCoveredComponent());

    }



    @Test
    public void TestremoveUncoveredComponent(){
        ComponentPool pool = new ComponentPool();
        ShipComponent component = pool.uncoverCoveredComponent();
        pool.removeUncoveredComponent(0);
        Assert.assertEquals(0, pool.getUncoveredTiles().size());
        ShipComponent component1 = pool.uncoverCoveredComponent();
        ShipComponent component2 = pool.uncoverCoveredComponent();
        Assert.assertThrows(IndexOutOfBoundsException.class, ()->pool.removeUncoveredComponent(3));
        Assert.assertThrows(IndexOutOfBoundsException.class, ()->pool.removeUncoveredComponent(-1));
    }
 */
}
