package it.polimi.ingsw.messages;

import it.polimi.ingsw.view.tui.CommandName;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Represents a command input received from a client.
 * The InputCommand class encapsulates details pertaining to the command's type,
 * sender, unique message identifier, the specific command being executed, and an
 * associated set of attributes expressed as a key-value mapping.
 */
public class InputCommand implements Serializable {
    private String type;
    private String sender;
    private Integer messageId;
    private CommandName command;
    HashMap<String, String> attributesMap;

    public InputCommand() {
    }

    public InputCommand( String sender, CommandName command, HashMap<String, String> attributesMap, Integer messageId) {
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

    public CommandName getCommand() {
        return command;
    }

    public void setCommand(CommandName command) {
        this.command = command;
    }

    public HashMap<String, String> getAttributesMap() {
        return attributesMap;
    }

    public void setAttributesMap(HashMap<String, String> attributesMap) {
        this.attributesMap = attributesMap;
    }
}
