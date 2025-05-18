package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Penalty;
import it.polimi.ingsw.model.Card.PenaltyType;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Data Transfer Object for Penalty.
 */
public class PenaltyDTO implements Serializable {
    private PenaltyType type;
    private Integer lostItems;
    private Integer numOfShots;
    private ArrayList<CannonFire> shotsList;

    public PenaltyDTO() {}

    public PenaltyType getType() {
        return type;
    }

    public void setType(PenaltyType type) {
        this.type = type;
    }

    public Integer getLostItems() {
        return lostItems;
    }

    public void setLostItems(Integer lostItems) {
        this.lostItems = lostItems;
    }

    public Integer getNumOfShots() {
        return numOfShots;
    }

    public void setNumOfShots(Integer numOfShots) {
        this.numOfShots = numOfShots;
    }

    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

    public Penalty toEntity(){
        Penalty penalty = new Penalty();
        penalty.setType(type);
        penalty.setLostItems(lostItems);
        penalty.setNumOfShots(numOfShots);
        penalty.setShotsList(shotsList);
        return penalty;
    }
}