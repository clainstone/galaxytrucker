package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;
import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class Penalty  {
    private PenaltyType type;
    private Optional<Integer> lostItems;
    private Optional<Integer> numOfShots;
    private ArrayList<CannonFire> shotsList;

    /**
     * Empty class constructor.
     */
    public Penalty() {
    }


    public PenaltyType getType() {
        return type;
    }


    public void setType(PenaltyType type) {
        this.type = type;
    }


    public Optional<Integer> getLostItems() {
        return lostItems;
    }


    public void setLostItems(Integer lostItems) {
        this.lostItems = Optional.ofNullable(lostItems);
    }


    public Optional<Integer> getNumOfShots() {
        return numOfShots;
    }


    public void setNumOfShots(Integer numOfShots) {
        this.numOfShots = Optional.ofNullable(numOfShots);
    }


    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }


    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

    /**
     * getter of DTO. it sets the LostItems, the NumOfShots and the ShotsList.
     * @return dto
     */
    public PenaltyDTO getDTO() {
        PenaltyDTO dto = new PenaltyDTO();
        dto.setType(type);
        if (lostItems != null) dto.setLostItems(lostItems.orElse(null));
        if (numOfShots != null) dto.setNumOfShots(numOfShots.orElse(null));
        if (shotsList != null) dto.setShotsList(shotsList);
        return dto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Penalty penalty = (Penalty) o;
        return type == penalty.type &&
                lostItems.equals(penalty.lostItems) &&
                numOfShots.equals(penalty.numOfShots) &&
                shotsList.equals(penalty.shotsList);
    }

    @Override
    public String toString() {
        return type.toString();
    }

}
