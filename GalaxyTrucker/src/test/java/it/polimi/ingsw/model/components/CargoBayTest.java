package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class CargoBayTest {
    CargoBay cargoBay;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        cargoBay = new CargoBay();
    }

    /**
     * Test setter and getter.
     */
    @Test
    void testCargoHoldType() {
        cargoBay.setCargoHoldType(CargoHoldType.NORMAL);
        assertEquals(CargoHoldType.NORMAL, cargoBay.getCargoHoldType());
        cargoBay.setCapacity(2);
        assertEquals(2, cargoBay.getCapacity());
    }

    /**
     * Test addGoods respects capacity and throws when full.
     */
    @Test
    void testAddGoods() throws BusyException {
        cargoBay.setCapacity(2);
        cargoBay.addGoods(new Goods(GoodsColor.RED));
        assertEquals(1, cargoBay.getGoods().size());
        assertEquals(GoodsColor.RED, cargoBay.getGoods().getFirst().getColor());
        cargoBay.addGoods(new Goods(GoodsColor.BLUE));
        assertEquals(2, cargoBay.getGoods().size());
        assertThrows(BusyException.class, () -> cargoBay.addGoods(new Goods(GoodsColor.RED)));
    }

    /**
     * Test removeGoods by index.
     */
    @Test
    void testRemoveGoods() throws InvalidIndexException, BusyException {
        cargoBay.setCapacity(2);
        cargoBay.addGoods(new Goods(GoodsColor.RED));
        assertThrows(InvalidIndexException.class, () -> cargoBay.removeGoods(-4));
        cargoBay.removeGoods(0);
        assertThrows(InvalidIndexException.class, () -> cargoBay.removeGoods(2));
    }

    /**
     * Test getGood.
     */
    @Test
    void testGetGoods() throws IndexOutOfBoundsException, BusyException {
        cargoBay.setCapacity(2);
        cargoBay.addGoods(new Goods(GoodsColor.RED));
        cargoBay.addGoods(new Goods(GoodsColor.BLUE));
        assertThrows(IndexOutOfBoundsException.class, () -> cargoBay.getGood(4));
        assertEquals(GoodsColor.BLUE, cargoBay.getGood(1).getColor());
        assertFalse(cargoBay.getGoods().isEmpty());
        cargoBay.reset();
        assertTrue(cargoBay.getGoods().isEmpty());
    }

    /**
     * Test clone.
     */
    @Test
    void testClone() throws Exception {
        cargoBay.setCapacity(1);
        cargoBay.addGoods(new Goods(GoodsColor.RED));
        CargoBay copy = cargoBay.clone();
        assertNotSame(cargoBay, copy);
        assertEquals(cargoBay.getCapacity(), copy.getCapacity());
        assertEquals(cargoBay.getGoods().size(), copy.getGoods().size());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        cargoBay.accept(visitor);
        verify(visitor).visit(cargoBay);
    }
}
