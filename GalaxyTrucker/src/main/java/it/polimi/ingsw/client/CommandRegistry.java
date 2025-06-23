package it.polimi.ingsw.client;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 * Central registry for all game commands. Maintains command definitions with their parameters (list of the name of keys),
 * descriptions, and usage hints. Every lightState contains one instance of this class.
 */

public class CommandRegistry implements Serializable {
    /**
     * A mapping between command names and their corresponding command definitions.
     * Each entry in this map associates a unique command name (as a String) with
     * a {@code CommandDefinition} object, which encapsulates details about the command,
     * such as its description, usage hints, and parameter keys.
     */
    private HashMap<CommandName, CommandDefinition> commandMap;

    // this field is only used with Jackson
    //private ArrayList<CommandDefinition> commands;

    public CommandRegistry() {
        commandMap = new HashMap<>();
    }
    /*
    // Jackson will use this to deserializze
    public void setCommands(ArrayList<CommandDefinition> commands) {
        this.commands = commands;
        for (CommandDefinition c : commands) {
            commandMap.put(c.getName(), c);
        }
    }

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
     * associates a command with his name
     * @param command
     */
    public void addCommand(CommandDefinition command) {
        commandMap.put(command.getName(), command);
    }

    /**
     * getter CommandDefinition based on its name
     * @param name
     * @return
     */
    public CommandDefinition getCommand(CommandName name) {
        return commandMap.get(name);
    }

    public boolean containsCommand(CommandName name) {
        return commandMap.containsKey(name);
    }

    /**
     * getter for commandMap, it returns an Array of CommandDefinition saved
     * @return commandMap.values()
     */
    public ArrayList<CommandDefinition> getCommands(){
        return new ArrayList<>(commandMap.values());
    }



}
