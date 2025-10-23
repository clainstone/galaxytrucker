package it.polimi.ingsw.client;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Central registry for game commands input information. Maintains command definitions with their parameters (list of the name of keys),
 * descriptions, and usage hints. Every player state contains one instance of this class.
 */
public class CommandRegistry implements Serializable {

    /**
     * A list of command definitions.
     * Each {@code CommandDefinition} instance in this list represents
     * the details of a command, such as its name, description, and usage hints.
     */
    private ArrayList<CommandDefinition> commandList;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     */
    public CommandRegistry() {
        commandList = new ArrayList<>();
    }

    /**
     * Class constructor that already adds a list of command definitions provided.
     *
     * @param commands the list of command definitions that need to be added to this <code>CommandRegistry</code>
     */
    @JsonCreator
    public CommandRegistry(@JsonProperty("commands") ArrayList<CommandDefinition> commands) {
        this();
        if (commands != null) {
            for (CommandDefinition command : commands) {
                commandList.add(command);
            }
        }
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Adds the provided command definition to this registry.
     *
     * @param command the command definition that needs to be added
     */
    public void addCommand(CommandDefinition command) {
        commandList.add(command);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gives access to the {@link CommandDefinition}s saved in this registry.
     *
     * @return an <code>ArrayList</code> containing the command definitions saved in this registry
     */
    public ArrayList<CommandDefinition> getCommands() {
        return commandList;
    }
}
