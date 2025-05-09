package it.polimi.ingsw.messages;

import it.polimi.ingsw.view.tui.CommandName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Represents a command input received from a client.
 * The InputCommand class encapsulates details pertaining to the command's type,
 * sender, unique message identifier, the specific command being executed, and an
 * associated set of attributes expressed as a key-value mapping.
 */
public class InputCommand implements Serializable {
    private String sender;
    private Integer messageId;
    private CommandName command;
    private ArrayList<String> attributesList;

    public InputCommand() {
    }

    public InputCommand( String sender, Integer messageId) {
        this.sender = sender;
        this.messageId = messageId;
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

    public void setAttributes(String input){
        if (input == null || input.isEmpty()) {
            this.attributesList = new ArrayList<>();
        }
        String[] tokens = input.trim().split("\\s+");
        this.attributesList = new ArrayList<>(Arrays.asList(tokens));
    }

    public void setCommand(CommandName command){
        this.command = command;
    }
}
