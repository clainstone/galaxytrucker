package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Penalty;
import it.polimi.ingsw.model.Card.PenaltyType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Data Transfer Object for Penalty.
 */
public class PenaltyDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(PenaltyDTO.class);
    private PenaltyType type;
    private Integer lostItems;
    private Integer numOfShots;
    private ArrayList<CannonFire> shotsList;

/*================================CONSTRUCTORS AREA==================================*/
    public PenaltyDTO() {
    }

/*================================GETTERS AREA==================================*/
    public PenaltyType getType() {
        return type;
    }

    public Integer getLostItems() {
        return lostItems;
    }

    public Integer getNumOfShots() {
        return numOfShots;
    }

    public ArrayList<CannonFire> getShotsList() {
        return shotsList;
    }

    /**
     * Creates a Penalty instance from this DTO.
     * Sets penalty type, lost items, number of shots, and shots list.
     *
     * @return a new Penalty with all penalty configurations
     */
    public Penalty getEntity() {
        Penalty penalty = new Penalty();
        penalty.setType(type);
        penalty.setLostItems(lostItems);
        penalty.setNumOfShots(numOfShots);
        penalty.setShotsList(shotsList);
        return penalty;
    }

//*================================SETTERS AREA==================================*/
    public void setType(PenaltyType type) {
        this.type = type;
    }

    public void setLostItems(Integer lostItems) {
        this.lostItems = lostItems;
    }

    public void setNumOfShots(Integer numOfShots) {
        this.numOfShots = numOfShots;
    }

    public void setShotsList(ArrayList<CannonFire> shotsList) {
        this.shotsList = shotsList;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    public PenaltyDTO clone() {
        try {
            PenaltyDTO penaltyDTO = (PenaltyDTO) super.clone();
            penaltyDTO.type = this.type;
            penaltyDTO.lostItems = this.lostItems;
            penaltyDTO.numOfShots = this.numOfShots;
            if (this.shotsList != null) penaltyDTO.shotsList = new ArrayList<>(this.shotsList);
            return penaltyDTO;
        } catch (CloneNotSupportedException e) {
            logger.error("Error cloning PenaltyDTO: " + e.getMessage());
            throw new RuntimeException();
        }
    }


}