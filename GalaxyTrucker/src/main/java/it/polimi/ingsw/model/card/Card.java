package it.polimi.ingsw.model.card;

import it.polimi.ingsw.controller.Visitor;
/**
 * Represents an abstract Card
 * @author Alessandro Palliccia
 */
public abstract class Card {
    /**
     * Represents the name of the card as is indicated on the physic one.
     * This attribute is used for graphical purposes and to indicate the player what card is this.
     */
    private final String name;
    /**
     * Represents the level of the card, it can be ONE, TWO or THREE
     */
    private final CardLevel level;
    /**
     * Indicates if this is a trial card
     */
    private final boolean isTrialRunCard;
    /**
     * Represents the unique ID o a card between all cards of the game
     */
    private final String uniqueID;

    /**
     * Card constructor
     * @param level of the card
     * @param trial specifies if the card is a part of the trial flight
     */
    public Card(CardLevel level, boolean trial,  String name, String id ){
        this.level = level;
        isTrialRunCard = trial;
        this.name = name;
        uniqueID = id;
    }

    /**
     * Getter of the level of the card
     * @return
     */
    public CardLevel getLevel(){
        return level;
    }

    /**
     * Getter of the name of the card.
     * @return
     */
    public String getName(){
        return name;
    }

    /**
     * method used in the Visitor design patter to execute card's logic
     * @param visitor, the reference to the visito
     */
    public void accept(Visitor visitor){
        visitor.visit(this);
    }

    public String getUniqueID(){
        return uniqueID;
    }
}
