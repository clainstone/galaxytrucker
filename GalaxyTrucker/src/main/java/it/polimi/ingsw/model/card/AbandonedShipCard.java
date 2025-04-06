package it.polimi.ingsw.model.card;

import it.polimi.ingsw.controller.Visitor;

import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedShipCard extends AttributeCards{
    /*public AbandonedShipCard(String id, String name, CardLevel level, boolean trial, Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                             Integer requiredCannonStrength, Integer requireCrewMembers,
                             Integer lostGoods) {
        super(id, name, level, trial,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
    }*/
    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
