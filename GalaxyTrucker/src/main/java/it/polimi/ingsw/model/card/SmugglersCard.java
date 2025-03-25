package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;
import it.polimi.ingsw.model.others.Goods;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards{
    private ArrayList<Goods> goodsList;
    private int numOfGoods;
    public SmugglersCard(CardLevel level, boolean trial, Command command, String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                         Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                         Optional<Integer> lostGoods,ArrayList<Goods> goodsList){
        super(level, trial, command, name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.goodsList = new ArrayList<>(goodsList);
        this.numOfGoods = goodsList.size();
    }
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }
    public int getNumOfGoods() {
        return numOfGoods;
    }

}
