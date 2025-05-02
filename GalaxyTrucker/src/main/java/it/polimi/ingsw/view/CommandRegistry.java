package it.polimi.ingsw.view;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Central registry for all game commands. Maintains command definitions with their parameters (list of the name of keys),
 * descriptions, and usage hints. Every lightState contains one instance of this class.
 */

public class CommandRegistry {
    /**
     * A mapping between command names and their corresponding command definitions.
     * Each entry in this map associates a unique command name (as a String) with
     * a {@code CommandDefinition} object, which encapsulates details about the command,
     * such as its description, usage hints, and parameter keys.
     */
    private HashMap<String, CommandDefinition> commandMap;

    public CommandRegistry() {}

    public void addCommand(CommandDefinition command) {
        commandMap.put(command.getName(), command);
    }

    public CommandDefinition getCommand(String name) {
        return commandMap.get(name);
    }

    public boolean containsCommand(String name) {
        return commandMap.containsKey(name);
    }

    public ArrayList<CommandDefinition> getCommands(){
        return new ArrayList<>(commandMap.values());
    }

}
