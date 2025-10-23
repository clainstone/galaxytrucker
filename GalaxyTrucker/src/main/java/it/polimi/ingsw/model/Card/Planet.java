package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class Planet implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Goods> goodsList;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Empty Class constructor
     */
    public Planet() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public Goods removeGood(int index) throws IndexOutOfBoundsException {
        return goodsList.remove(index);
    }

    public Goods getGood(int index) throws IndexOutOfBoundsException {
        return goodsList.get(index);
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter of GoodsList.
     *
     * @return goodsList
     */
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    /**
     * getter of NumOfGoods
     *
     * @return goodsList.size
     */
    public int getNumOfGoods() {
        return goodsList.size();
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of GoodsList.
     *
     * @param goodsList
     */
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Planet planet = (Planet) o;
        return goodsList.equals(planet.goodsList);
    }

}
