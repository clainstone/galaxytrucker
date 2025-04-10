package it.polimi.ingsw.messages;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InputMessage extends Message {


    /**
     * Represents a specific command associated with the input message.
     * This variable is utilized to define the action or intent encapsulated within the message.
     */
    private String command;
    /**
     * Represents a list of attributes associated with the input message.
     * This variable is used to store additional details or properties
     * that complement the primary action or intent specified by the message.
     */
    HashMap<String, ?> attributesMap;

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public HashMap<String, ?> getAttributesMap() {
        return attributesMap;
    }

    public void setAttributesList(HashMap<String, ?> attributesMap) { //la conversione di tipo viene fatta in automatico, la mappa diventa : <Stringa, ?>, in seguito nel playerstate é necessario controllare che i valori di cui si fa la get abbiano tipo corretto
        this.attributesMap = attributesMap;
    }
}
