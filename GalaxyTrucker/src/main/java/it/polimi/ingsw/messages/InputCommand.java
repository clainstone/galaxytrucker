package it.polimi.ingsw.messages;

import java.util.HashMap;

public class InputCommand {
    private String type;
    private String sender;
    private Integer messageId;
    private String command;
    HashMap<String, String> attributesMap;

    public InputCommand() {
    }

    public InputCommand(String type, String sender, String command, HashMap<String, String> attributesMap, Integer messageId) {
        this.type = type;
        this.sender = sender;
        this.messageId = messageId;
        this.command = command;
        this.attributesMap = attributesMap;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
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

    public void setAttributesMap(HashMap<String, String> attributesMap) {
        this.attributesMap = attributesMap;
    }
}
