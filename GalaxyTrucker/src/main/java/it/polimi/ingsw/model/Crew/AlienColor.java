package it.polimi.ingsw.model.Crew;

import java.io.Serializable;

/**
 * JAVADOC CHECKED(temp note)
 * List of possible alien colors
 * @author Daniele Panza
 */
public enum AlienColor implements Serializable {

    /**
     * color purple
     */
    PURPLE("p"),
    /**
     * color brown
     */
    BROWN("b");



    private String commandString;

    AlienColor(String commandString){
        this.commandString = commandString;
    }

    public String getCommandString(){
        return commandString;
    }

}