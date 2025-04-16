package it.polimi.ingsw.model.card;


import it.polimi.ingsw.model.Visitor;
import it.polimi.ingsw.model.others.*;

import java.util.*;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard extends AttributeCards {
    private ArrayList<Goods> goodsList;


    /**
     * Default constructor
     */
    public AbandonedStationCard() {
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    public int getNumOfGoods() {
        return numOfGoods;
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
