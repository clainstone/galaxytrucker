package it.polimi.ingsw.client;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Central registry for game commands input information. Maintains command definitions with their parameters (list of the name of keys),
 * descriptions, and usage hints. Every player state contains one instance of this class.
 */
public class CommandRegistry implements Serializable {

    /**
     * A mapping between command names and their corresponding command definitions.
     * Each entry in this map associates a unique command name with
     * a {@code CommandDefinition} instance representing the details of the
     * command to be registered, such as its name, description, and usage hints.
     */
    private HashMap<CommandName, CommandDefinition> commandMap;

    /**
     * Class constructor.
     */
    public CommandRegistry() {
        commandMap = new HashMap<>();
    }

    /**
     * Class constructor that already adds a list of command definitions provided.
     *
     * @param commands the list of definitions of the commands that need to be added to this <code>CommandRegistry</code>
     */
    @JsonCreator
    public CommandRegistry(@JsonProperty("commands") ArrayList<CommandDefinition> commands) {
        this();
        if (commands != null) {
            for (CommandDefinition command : commands) {
                commandMap.put(command.getName(), command);
            }
        }
    }

    /**
     * Adds the provided command, along with its definition, to this registry.
     *
     * @param command the definition of the command that needs to be added
     */
    public void addCommand(CommandDefinition command) {
        commandMap.put(command.getName(), command);
    }

    /**
     * getter CommandDefinition based on its name
     *
     * @param name
     * @return commandMap
     */
    public CommandDefinition getCommand(CommandName name) {
        return commandMap.get(name);
    }

    /**
     * @param name
     * @return
     */
    public boolean containsCommand(CommandName name) {
        return commandMap.containsKey(name);
    }

    /**
     * Gives access to the {@link CommandDefinition}s saved in this registry.
     * It does so by turning the map in which the definitions are saved into an <code>ArrayList</code> before returning it.
     *
     * @return an <code>ArrayList</code> containing the command definitions saved in this registry
     */
    public ArrayList<CommandDefinition> getCommands() {
        return new ArrayList<>(commandMap.values());
    }
}
