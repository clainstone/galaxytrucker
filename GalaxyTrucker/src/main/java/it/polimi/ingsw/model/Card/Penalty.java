package it.polimi.ingsw.model.Card;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Optional;

import static java.lang.Integer.parseInt;
import static java.lang.Integer.valueOf;

/**
 * @author Alessandro Palliccia
 */
public class Penalty implements Serializable {

    private PenaltyType type;
    private Optional<Integer> lostItems;
    private Optional<Integer> numOfShots;
    private ArrayList<CannonFire> shotsList;
    public Penalty() {}

    public PenaltyType getType() {
        return type;
    }
    public void setType(PenaltyType type) {
       this.type = type;
    }

    public Optional<Integer> getLostItems(){
       return lostItems;
    }
    public void setLostItems(Integer lostItems) {
       this.lostItems = Optional.of(lostItems);
    }

    public Optional<Integer> getNumOfShots(){
       return numOfShots;
    }
    public void setNumOfShots(Integer numOfShots) {
       this.numOfShots = Optional.of(numOfShots);
    }

    public ArrayList<CannonFire> getShotsList(){
       return shotsList;
    }
    public void setShotsList(ArrayList<CannonFire> shotsList){
       this.shotsList = shotsList;
    }

}
