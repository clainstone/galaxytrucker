package it.polimi.ingsw.model.card;

import java.util.function.Consumer;
import it.polimi.ingsw.model.command.*;
/**
 * Represents an abstract Card
 * @author Alessandro Palliccia
 */
public abstract class Card {
    String name;
    CardLevel level;
    Command command;
    boolean isTrialRunCard;

    /**
     * Card constructor
     * @param level of the card
     * @param trial specifies if the card is a part of the trial flight
     * @param command the command that represents card's logic
     */
    public Card(CardLevel level, boolean trial, Command command, String name){
        this.level = level;
        isTrialRunCard = trial;
        this.command = command;
        this.name = name;
    }

    public Command getCommand(){
        return command;
    }

    public CardLevel getLevel(){
        return level;
    }

    public String getName(){
        return name;
    }
}
