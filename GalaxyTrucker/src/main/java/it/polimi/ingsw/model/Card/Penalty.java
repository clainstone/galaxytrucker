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

    /**
     * getter Type.
     * @return Type the type of penalty
     */
    public PenaltyType getType() {
        return type;
    }

    /**
     * setter of type.
     * @param type
     */
    public void setType(PenaltyType type) {
        this.type = type;
    }

    /**
     * getter of lost items.
     * @return lostItems
     */
    public Optional<Integer> getLostItems() {
        return lostItems;
    }

    /**
     * setter of LostItems.
     * @param lostItems
     */
    public void setLostItems(Integer lostItems) {
        this.lostItems = Optional.ofNullable(lostItems);
    }

    /**
     * getter of NumOfShots.
     * @return numOfShots
     */
    public Optional<Integer> getNumOfShots() {
        return numOfShots;
    }

    /**
     * setter of NumfofShots.
     * @param numOfShots
     */
    public void setNumOfShots(Integer numOfShots) {
        this.numOfShots = Optional.ofNullable(numOfShots);
    }

    /**
     * getter of shotsList.
     * @return
     */
    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    /**
     * stter of ShotsList.
     * @param shotsList
     */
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
