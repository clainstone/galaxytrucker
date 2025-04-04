package it.polimi.ingsw.model.card;

import it.polimi.ingsw.controller.Visitor;

import static java.lang.Boolean.parseBoolean;

/**
 * Represents an abstract Card
 * @author Alessandro Palliccia
 */
public abstract class Card {
    /**
     * Represents the name of the card as is indicated on the physic one.
     * This attribute is used for graphical purposes and to indicate the player what card is this.
     */
    private String name;
    /**
     * Represents the level of the card, it can be ONE, TWO or THREE
     */
    private CardLevel level;
    /**
     * Indicates if this is a trial card
     */
    private boolean isTrialRunCard;
    /**
     * Represents the unique ID o a card between all cards of the game
     */
    private String uniqueID;

    /**
     * Constructor used from Jackson framework to deserialize JSON messages
     */
    public Card(){}
    /**
     * Getter of the level of the card
     * @return
     */
    public CardLevel getLevel(){
        return level;
    }

    public void setLevel(String level){
        this.level = CardLevel.valueOf(level);
    }

    /**
     * Getter of the name of the card.
     * @return
     */
    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    /**
     * method used in the Visitor design patter to execute card's logic
     * @param visitor, the reference to the visitor
     */
    public void accept(Visitor visitor){
        visitor.visit(this);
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

    public void setisTrialRunCard(String isTrialRunCard){
        this.isTrialRunCard = parseBoolean(isTrialRunCard);
    }

}
