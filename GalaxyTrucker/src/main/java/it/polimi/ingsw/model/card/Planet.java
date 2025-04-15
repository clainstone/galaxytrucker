package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.others.*;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class Planet {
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

}
