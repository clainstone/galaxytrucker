package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;
import it.polimi.ingsw.model.others.*;
import java.util.*;
/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard  extends AttributeCards{
    private ArrayList<Goods> goodsList;
    private int numOfGoods;
    public AbandonedStationCard(CardLevel level, boolean trial, Command command, String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                                Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                                Optional<Integer> lostGoods,List<Goods> goodsList) {
        super(level, trial, command, name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.goodsList = new ArrayList<>(goodsList);
        numOfGoods = goodsList.size();
    }
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    public int getNumOfGoods() {
        return numOfGoods;
    }
}
