package it.polimi.ingsw.model.Card;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;

/**
 * Represents an abstract Card
 * @author Alessandro Palliccia
 */

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "name", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = AbandonedShipCard.class, name = "ABANDONED_SHIP_CARD"),
        @JsonSubTypes.Type(value = AbandonedStationCard.class, name = "ABANDONED_STATION_CARD"),
        @JsonSubTypes.Type(value = CombatZoneCard.class, name = "COMBAT_ZONE_CARD"),
        @JsonSubTypes.Type(value = EpidemicCard.class, name = "EPIDEMIC_CARD"),
        @JsonSubTypes.Type(value = MeteorCard.class, name = "METEOR_CARD"),
        @JsonSubTypes.Type(value = OpenSpaceCard.class, name = "OPENSPACE_CARD"),
        @JsonSubTypes.Type(value = PiratesCard.class, name = "PIRATES_CARD"),
        @JsonSubTypes.Type(value = PlanetCard.class, name = "PLANET_CARD"),
        @JsonSubTypes.Type(value = SabotageCard.class, name = "SABOTAGE_CARD"),
        @JsonSubTypes.Type(value = SlaversCard.class, name = "SLAVERS_CARD"),
        @JsonSubTypes.Type(value = SmugglersCard.class, name = "SMUGGLERS_CARD"),
        @JsonSubTypes.Type(value = StardustCard.class, name = "STARDUST_CARD")
})

public abstract class Card implements Serializable {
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
     *  Indicates if this is a trial Card
     */
    private boolean isTrialRunCard;
    /**
     *  Represents the unique ID o a Card between all cards of the game
     */
    private String uniqueID;
    /**
     *  Constructor used from Jackson framework to deserialize JSON messages
     */
    public Card(){}

    /**
     * Retrieves the level of the card.
     * The level can be ONE, TWO, or THREE.
     * @return the level of the card as a {@code CardLevel} enum.
     */
    public CardLevel getLevel(){
        return level;
    }
    public void setLevel(CardLevel level){
        this.level = level;
    }
    /**
     *  Getter of the name of the Card.
     * @return
     */
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getUniqueID(){
        return uniqueID;
    }
    public void setUniqueID(String uniqueID){
        this.uniqueID = uniqueID;
    }
    public boolean isTrialRunCard(){
        return isTrialRunCard;
    }
    public void setIsTrialRunCard(Boolean isTrialRunCard){
        this.isTrialRunCard = isTrialRunCard;
    }
    public abstract void accept(CardVisitor visitor);

    public abstract void accept(AttributeExtractorVisitor attributeExtractorVisitor);
    public abstract void accept(PrintVisitor printVisitor);

}
