package it.polimi.ingsw.model.card;


import it.polimi.ingsw.controller.Visitor;
import it.polimi.ingsw.model.others.Goods;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards{
    private ArrayList<Goods> goodsList;
    private int numOfGoods;
    /*public SmugglersCard(String id, String name,CardLevel level, boolean trial,  Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                         Integer requiredCannonStrength, Integer requireCrewMembers,
                         Integer lostGoods,ArrayList<Goods> goodsList){
        super(id,name,level, trial,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.goodsList = new ArrayList<>(goodsList);
        this.numOfGoods = goodsList.size();
    }*/
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }
    public int getNumOfGoods() {
        return numOfGoods;
    }
    public void setNumOfGoods(int numOfGoods) {
        this.numOfGoods = numOfGoods;
    }

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
