package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * @author Giosia Pacilli
 */

public class PlanetTest {
    private Planet planet;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        planet = new Planet();
    }

    @Test
    public void testPlanet() {
        ArrayList<Goods> goodsList = new ArrayList<Goods>();
        goodsList.add(new Goods(GoodsColor.RED));
        goodsList.add(new Goods(GoodsColor.BLUE));
        goodsList.add(new Goods(GoodsColor.GREEN));
        goodsList.add(new Goods(GoodsColor.YELLOW));

        planet.setGoodsList(goodsList);
        assertFalse(planet.getGoodsList().isEmpty());
        assertEquals(planet.getGoodsList().size(), goodsList.size());
        assertEquals(planet.getGoodsList(), goodsList);
        assertEquals(4, planet.getNumOfGoods());
    }
}
