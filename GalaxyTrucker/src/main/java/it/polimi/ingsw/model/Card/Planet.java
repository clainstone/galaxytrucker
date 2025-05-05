package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.model.Goods.*;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class Planet implements Serializable {
    private ArrayList<Goods> goodsList;

    public Planet() {}

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    public int getNumOfGoods() {
        return goodsList.size();
    }

    public Goods removeGood(int index) throws IndexOutOfBoundsException {
        return goodsList.remove(index);
    }

    public Goods getGood(int index) throws IndexOutOfBoundsException {
        return goodsList.get(index);
    }

}
