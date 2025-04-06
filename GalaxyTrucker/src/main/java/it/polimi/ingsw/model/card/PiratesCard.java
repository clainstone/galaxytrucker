package it.polimi.ingsw.model.card;



import it.polimi.ingsw.controller.Visitor;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class PiratesCard extends AttributeCards{
    private int numOfShots;
    private ArrayList<CannonFire> shotsList;
    /*public PiratesCard(String id, String name,CardLevel level, boolean trial, Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                       Integer requiredCannonStrength, Integer requireCrewMembers,
                       Integer lostGoods,ArrayList<CannonFire> shotsList){
        super(id, name, level, trial, lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.shotsList = new ArrayList<CannonFire>(shotsList);
        this.numOfShots = shotsList.size();
    }*/

    public ArrayList<CannonFire> getShotsList(){
        return shotsList;
    }
    public void setShotsList(ArrayList<CannonFire> shotsList){
        this.shotsList = shotsList;
    }
    public int getNumOfShots(){
        return numOfShots;
    }

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
