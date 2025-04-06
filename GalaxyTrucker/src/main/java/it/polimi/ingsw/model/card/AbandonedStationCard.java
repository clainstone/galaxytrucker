package it.polimi.ingsw.model.card;

import it.polimi.ingsw.controller.Visitor;
import it.polimi.ingsw.model.others.*;
import java.util.*;
/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard  extends AttributeCards{
    private ArrayList<Goods> goodsList;
    private int numOfGoods;
    /*public AbandonedStationCard(String id, String name, CardLevel level, boolean trial,  Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                                Integer requiredCannonStrength, Integer requireCrewMembers,
                                Integer lostGoods,List<Goods> goodsList) {
        super(id, name,level, trial, lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.goodsList = new ArrayList<>(goodsList);
        numOfGoods = goodsList.size();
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

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }

}
