package it.polimi.ingsw.dto.dto.Card;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Card.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;



/**
 * Abstract Data Transfer Object for cards.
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
    private String name;
    private CardLevel level;
    private boolean isTrialRunCard;
    private String uniqueID;

    private static final Logger logger = LogManager.getLogger(CardDTO.class);

    public CardDTO() {}

    public CardLevel getLevel() {
        return level;
    }

    public void setLevel(CardLevel level) {
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUniqueID() {
        return uniqueID;
    }

    public void setUniqueID(String uniqueID) {
        this.uniqueID = uniqueID;
    }

    public boolean isTrialRunCard() {
        return isTrialRunCard;
    }

    public void setIsTrialRunCard(Boolean isTrialRunCard) {
        this.isTrialRunCard = isTrialRunCard;
    }

    /**
     * Creates and populates a new {@link Card} instance with the values from this {@code CardDTO}.
     * @return a new {@code Card} instance populated with the values from this {@code CardDTO}
     */
    public abstract Card toEntity();

    /**
     * Populates the given {@link Card} instance with the values from this {@code CardDTO}.
     *
     * @param card the {@code Card} instance to populate
     * @return the populated {@code Card} instance
     */
    protected Card toEntity(Card card) {
        card.setName(this.getName());
        card.setLevel(this.getLevel());
        card.setIsTrialRunCard(this.isTrialRunCard());
        card.setUniqueID(this.getUniqueID());
        return card;
    }

    public CardDTO clone() {
        try {
            CardDTO clone = (CardDTO) super.clone();
            clone.name = this.name;
            clone.level = this.level;
            clone.isTrialRunCard = this.isTrialRunCard;
            clone.uniqueID = this.uniqueID;
            return clone;
        }
        catch (CloneNotSupportedException e) {
            logger.error("Error cloning CardDTO: " + e.getMessage());
            throw new RuntimeException();
        }

    }


}