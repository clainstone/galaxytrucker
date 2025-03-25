package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class PiratesCard extends AttributeCards{
    private int numOfShots;
    private ArrayList<CannonFire> shotsList;
    public PiratesCard(CardLevel level, boolean trial, Command command, String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                       Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                       Optional<Integer> lostGoods,ArrayList<CannonFire> shotsList){
        super(level, trial, command, name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.shotsList = new ArrayList<CannonFire>(shotsList);
        this.numOfShots = shotsList.size();
    }

    public ArrayList<CannonFire> getShotsList(){
        return shotsList;
    }
    public int getNumOfShots(){
        return numOfShots;
    }
}
