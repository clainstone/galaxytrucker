package it.polimi.ingsw.model.Card;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;

import java.util.Objects;

/**
 * Represents an abstract Card
 *
 * @author Alessandro Palliccia
 */

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "name", visible = true)
@JsonSubTypes({@JsonSubTypes.Type(value = AbandonedShipCard.class, name = "ABANDONED_SHIP_CARD"), @JsonSubTypes.Type(value = AbandonedStationCard.class, name = "ABANDONED_STATION_CARD"), @JsonSubTypes.Type(value = CombatZoneCard.class, name = "COMBAT_ZONE_CARD"), @JsonSubTypes.Type(value = EpidemicCard.class, name = "EPIDEMIC_CARD"), @JsonSubTypes.Type(value = MeteorCard.class, name = "METEOR_CARD"), @JsonSubTypes.Type(value = OpenSpaceCard.class, name = "OPENSPACE_CARD"), @JsonSubTypes.Type(value = PiratesCard.class, name = "PIRATES_CARD"), @JsonSubTypes.Type(value = PlanetCard.class, name = "PLANET_CARD"), @JsonSubTypes.Type(value = SabotageCard.class, name = "SABOTAGE_CARD"), @JsonSubTypes.Type(value = SlaversCard.class, name = "SLAVERS_CARD"), @JsonSubTypes.Type(value = SmugglersCard.class, name = "SMUGGLERS_CARD"), @JsonSubTypes.Type(value = StardustCard.class, name = "STARDUST_CARD")})

public abstract class Card {

    /**
     * Represents the name of the Card as is indicated on the physic one.
     * This attribute is used for graphical purposes and to indicate the player what Card is this.
     */
    private String name;
    /**
     * Represents the level of the Card, it can be ONE, TWO, or THREE
     */
    private CardLevel level;
    /**
     * Indicates if this is a trial Card
     */
    private boolean isTrialRunCard;
    /**
     * Represents the unique ID o a Card between all cardsLevelTwo of the game
     */
    private String uniqueID;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructor used from Jackson framework to deserialize JSON messages
     */
    public Card() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public abstract void accept(CardVisitor visitor);

    public abstract void accept(AttributeExtractorVisitor attributeExtractorVisitor);

    public abstract void accept(PrintVisitor printVisitor);

    /**
     * Populates the given {@link CardDTO} instance with the values from this {@code Card}.
     *
     * @param cardDTO the {@code CardDTO} instance to populate
     */
    public void populateDTO(CardDTO cardDTO) {
        cardDTO.setName(this.getName());
        cardDTO.setLevel(this.getLevel());
        cardDTO.setIsTrialRunCard(this.isTrialRunCard());
        cardDTO.setUniqueID(this.getUniqueID());
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the level of the card.
     * The level can be ONE, TWO, or THREE.
     *
     * @return the level of the card as a {@code CardLevel} enum.
     */
    public CardLevel getLevel() {
        return level;
    }

    /**
     * Getter of the name of the Card.
     *
     * @return
     */
    public String getName() {
        return name;
    }

    public String getUniqueID() {
        return uniqueID;
    }

    public boolean isTrialRunCard() {
        return isTrialRunCard;
    }

    public boolean getIsTrialRunCard() {
        return isTrialRunCard;
    }

    /**
     * Populates a new {@link CardDTO} instance with the values from this {@code Card}.
     *
     * @return a new {@code CardDTO} instance populated with the values from this {@code Card}
     */
    public abstract CardDTO getDTO();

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

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card that = (Card) o;
        return Objects.equals(this.uniqueID, that.uniqueID);
    }

}
