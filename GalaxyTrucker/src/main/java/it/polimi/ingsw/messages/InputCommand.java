package it.polimi.ingsw.messages;

import it.polimi.ingsw.client.CommandName;

import java.io.Serial;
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
    @Serial
    private static final long serialVersionUID = 1L;
    private String sender;
    private Integer messageId;
    private CommandName command;
    private ArrayList<String> attributesList;

/*================================CONSTRUCTORS AREA==================================*/
    public InputCommand() {
    }

    /**
     * class constructor.
     *
     * @param sender    the player's nickname who sent the command
     * @param messageId Message serial number
     */
    public InputCommand(String sender, Integer messageId) {
        this.sender = sender;
        this.messageId = messageId;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the sender of the input command.
     *
     * @return a string representing the sender's identifier.
     */
    public String getSender() {
        return sender;
    }

    /**
     * Retrieves the unique message identifier associated with the input command.
     *
     * @return an Integer representing the message ID.
     */
    public Integer getMessageId() {
        return messageId;
    }

    /**
     * Retrieves the specific command assigned to this input command.
     *
     * @return the command of type {@link CommandName} associated with this input.
     */
    public CommandName getCommand() {
        return command;
    }

    /**
     * Retrieves the list of attributes associated with the input command.
     * The attributes are represented as a list of strings.
     *
     * @return an ArrayList of strings representing the attributes of the input command.
     */
    public ArrayList<String> getAttributesList() {
        return attributesList;
    }

//*================================SETTERS AREA==================================*/
    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    /**
     * Sets the attributes of the input command by parsing the provided string.
     * The input string is split into tokens based on whitespace, and each token is added
     * to the attributes list. If the input is null or empty, the attributes list is initialized
     * as an empty list.
     *
     * @param input a string containing attributes separated by whitespace, which will be split
     *              and added to the attributes list. If null or empty, the attributes list will
     *              be set to an empty list.
     */
    public void setAttributes(String input) {
        if (input == null || input.isEmpty()) {
            this.attributesList = new ArrayList<>();
        }
        String[] tokens = input.trim().split("\\s+");
        this.attributesList = new ArrayList<>(Arrays.asList(tokens));
    }

    /**
     * Sets the command associated with the input command.
     *
     * @param command the {@link CommandName} to be assigned as the command for this input
     */
    public void setCommand(CommandName command) {
        this.command = command;
    }
}
