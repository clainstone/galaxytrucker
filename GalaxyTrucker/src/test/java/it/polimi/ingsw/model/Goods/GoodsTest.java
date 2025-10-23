package it.polimi.ingsw.model.Goods;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Giosia Pacilli
 */

public class GoodsTest {
    Goods goods;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        goods = new Goods();
    }

    /**
     * Test getter and setter.
     */
    @Test
    public void testColorGoods() {
        goods.setColor(GoodsColor.RED);
        assertEquals(GoodsColor.RED, goods.getColor());
        goods.setColor(GoodsColor.BLUE);
        assertEquals(GoodsColor.BLUE, goods.getColor());
        goods.setColor(GoodsColor.GREEN);
        assertEquals(GoodsColor.GREEN, goods.getColor());
        goods.setColor(GoodsColor.YELLOW);
        assertEquals(GoodsColor.YELLOW, goods.getColor());
    }
}
