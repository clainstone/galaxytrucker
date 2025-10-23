package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.dto.dto.Card.PenaltyDTO;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class Penalty {
    private PenaltyType type;
    private Optional<Integer> lostItems;
    private Optional<Integer> numOfShots;
    private ArrayList<CannonFire> shotsList;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Empty class constructor.
     */
    public Penalty() {
    }


/*================================GETTERS AREA==================================*/
    public PenaltyType getType() {
        return type;
    }

    public Optional<Integer> getLostItems() {
        return lostItems;
    }

    public Optional<Integer> getNumOfShots() {
        return numOfShots;
    }

    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    /**
     * getter of DTO. it sets the LostItems, the NumOfShots and the ShotsList.
     *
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

//*================================SETTERS AREA==================================*/
    public void setType(PenaltyType type) {
        this.type = type;
    }

    public void setLostItems(Integer lostItems) {
        this.lostItems = Optional.ofNullable(lostItems);
    }

    public void setNumOfShots(Integer numOfShots) {
        this.numOfShots = Optional.ofNullable(numOfShots);
    }

    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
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
