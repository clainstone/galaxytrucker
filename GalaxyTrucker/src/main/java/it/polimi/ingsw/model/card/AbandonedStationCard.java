package it.polimi.ingsw.model.card;


import it.polimi.ingsw.visitor.CardVisitor;
import it.polimi.ingsw.model.others.*;

import java.util.*;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard extends AttributeCards {
    private ArrayList<Goods> goodsList;
    private int numOfGoods;

    /**
     * Default constructor
     */
    public AbandonedStationCard() {
    }

    public ArrayList<Goods> getGoodsList() {
        return new ArrayList<>(goodsList);
    }

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = new ArrayList<>(goodsList);
    }

    public int getNumOfGoods() {
        return numOfGoods;
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
