package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class CargoBayTest {
    CargoBay cargoBay;

    @BeforeEach
    public void setUp() {
        cargoBay = new CargoBay();
    }

    @Test
    public void testGetSet(){
        cargoBay.setCapacity(2);
        assertEquals(2, cargoBay.getCapacity());
        ArrayList<Goods> goods = new ArrayList<>();
        cargoBay.setGoods(goods);
        assertEquals(goods, cargoBay.getGoods());
        cargoBay.setCargoHoldType(CargoHoldType.SPECIAL);
        assertEquals(CargoHoldType.SPECIAL, cargoBay.getCargoHoldType());
    }
/*
    @Test
    public void testAddAndRemoveGood(){
        Goods good = new Goods();
        Goods good2 = new Goods();
        good.setColor(GoodsColor.RED);
        good2.setColor(GoodsColor.BLUE);

        cargoBay.setCapacity(2);
        cargoBay.setCargoHoldType(CargoHoldType.SPECIAL);

        assertTrue(cargoBay.addGoods(good));
        assertTrue(cargoBay.addGoods(good2));
        //assertTrue(cargoBay.removeGoods(good));
        //assertTrue(cargoBay.removeGoods(good2));

        cargoBay.setCapacity(3);
        cargoBay.setCargoHoldType(CargoHoldType.NORMAL);
        assertFalse(cargoBay.addGoods(good));
        assertTrue(cargoBay.addGoods(good2));
        assertTrue(cargoBay.hasFreeSpace());

    }


 */
}
