package it.polimi.ingsw.messages;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
    HashMap<String, String> attributesMap;

    /**
     * No-args constructor
     */
    public InputMessage() {}


    public InputMessage(String type, String sender, String command, HashMap<String, String> attributesMap, Integer messageId) {
        super(type, sender, messageId);
        this.command = command;
        this.attributesMap = attributesMap;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public HashMap<String, String> getAttributesMap() {
        return attributesMap;
    }


}
