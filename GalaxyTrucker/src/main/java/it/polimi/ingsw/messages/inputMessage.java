package it.polimi.ingsw.messages;

import java.util.List;

public class inputMessage extends Message {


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
    List<String> attributesList;

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public List<String> getAttributesList() {
        return attributesList;
    }

    public void setAttributesList(List<String> attributesList) {
        this.attributesList = attributesList;
    }
}
