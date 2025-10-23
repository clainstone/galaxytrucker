package it.polimi.ingsw.dto.dto.Card;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;


/**
 * Abstract Data Transfer Object for cardsLevelTwo.
 * Encapsulates the basic properties shared by all card types for data transfer between application layers.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "name", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = AbandonedShipCardDTO.class, name = "ABANDONED_SHIP_CARD"),
        @JsonSubTypes.Type(value = AbandonedStationCardDTO.class, name = "ABANDONED_STATION_CARD"),
        @JsonSubTypes.Type(value = CombatZoneCardDTO.class, name = "COMBAT_ZONE_CARD"),
        @JsonSubTypes.Type(value = EpidemicCardDTO.class, name = "EPIDEMIC_CARD"),
        @JsonSubTypes.Type(value = MeteorCardDTO.class, name = "METEOR_CARD"),
        @JsonSubTypes.Type(value = OpenSpaceCardDTO.class, name = "OPENSPACE_CARD"),
        @JsonSubTypes.Type(value = PiratesCardDTO.class, name = "PIRATES_CARD"),
        @JsonSubTypes.Type(value = PlanetCardDTO.class, name = "PLANET_CARD"),
        @JsonSubTypes.Type(value = SabotageCardDTO.class, name = "SABOTAGE_CARD"),
        @JsonSubTypes.Type(value = SlaversCardDTO.class, name = "SLAVERS_CARD"),
        @JsonSubTypes.Type(value = SmugglersCardDTO.class, name = "SMUGGLERS_CARD"),
        @JsonSubTypes.Type(value = StardustCardDTO.class, name = "STARDUST_CARD")
})
public abstract class CardDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(CardDTO.class);
    private String name;
    private CardLevel level;
    private boolean isTrialRunCard;
    private String uniqueID;

/*================================CONSTRUCTORS AREA==================================*/
    public CardDTO() {
    }

/*================================GETTERS AREA==================================*/
    public CardLevel getLevel() {
        return level;
    }

    public String getName() {
        return name;
    }

    public String getUniqueID() {
        return uniqueID;
    }

    public boolean isTrialRunCard() {
        return isTrialRunCard;
    }

    /**
     * Creates and populates a new {@link Card} instance with the values from this {@code CardDTO}.
     *
     * @return a new {@code Card} instance populated with the values from this {@code CardDTO}
     */
    public abstract Card getEntity();

//*================================SETTERS AREA==================================*/
    public void setLevel(CardLevel level) {
        this.level = level;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUniqueID(String uniqueID) {
        this.uniqueID = uniqueID;
    }

    public void setIsTrialRunCard(Boolean isTrialRunCard) {
        this.isTrialRunCard = isTrialRunCard;
    }

/*================================NOT PUBBLIC METHODS AREA==================================*/
    /**
     * Populates the given {@link Card} instance with the values from this {@code CardDTO}.
     *
     * @param card the {@code Card} instance to populate
     */
    protected void populateEntity(Card card) {
        card.setName(this.name);
        card.setLevel(this.level);
        card.setIsTrialRunCard(this.isTrialRunCard);
        card.setUniqueID(this.uniqueID);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    public CardDTO clone() {
        try {
            CardDTO clone = (CardDTO) super.clone();
            clone.name = this.name;
            clone.level = this.level;
            clone.isTrialRunCard = this.isTrialRunCard;
            clone.uniqueID = this.uniqueID;
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Error cloning CardDTO: " + e.getMessage());
            throw new RuntimeException();
        }

    }


}