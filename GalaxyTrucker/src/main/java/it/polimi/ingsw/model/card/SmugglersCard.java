package it.polimi.ingsw.model.card;


import it.polimi.ingsw.model.Visitor;
import it.polimi.ingsw.model.others.Goods;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards{
    private ArrayList<Goods> rewardGoodsList;

    public void setRewardGoodsList(ArrayList<Goods> goodsList) {
        this.rewardGoodsList = goodsList;
    }
    public ArrayList<Goods> getRewardGoodsList() {
        return rewardGoodsList;
    }

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
