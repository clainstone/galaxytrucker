package it.polimi.ingsw.model.card;


import it.polimi.ingsw.model.others.Goods;
import it.polimi.ingsw.visitor.CardVisitor;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards{
    private ArrayList<Goods> goodsList;

    public void setRewardGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }
    public ArrayList<Goods> getRewardGoodsList() {
        return goodsList;
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

}
