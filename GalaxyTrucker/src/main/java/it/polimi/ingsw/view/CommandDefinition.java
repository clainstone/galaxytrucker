package it.polimi.ingsw.view;

import it.polimi.ingsw.view.tui.CommandName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the definition of a command within the application's view layer.
 * A command definition includes the name of the command, its usage hints, and
 * the list of keys or parameters associated with it.
 * This class is designed to encapsulate all the metadata required for defining
 * a command, making it easier to manage and reference commands within the system,
 * such as in a command registry.
 */
public class CommandDefinition implements Serializable {
    private final CommandName name;

    private String description;
    private final String hints;
    /**
     * A list of keys associated with the command. Every {@code InputCommand} got an attributes map.
     */
    private final ArrayList<String> keysList;

    public CommandDefinition(CommandName name, String hints, ArrayList<String> keysList, String description) {
        this.name = name;
        this.hints = hints;
        this.keysList = keysList;
        this.description = description;
    }

    /**
     * Retrieves the name of the command associated with this command definition.
     * @return the {@code CommandName} of this command definition.
     */
    public CommandName getName() {
        return name;
    }

    /**
     * Retrieves the usage hints associated with this command definition.
     * @return a String representing the usage hints for the command.
     */
    public String getHints() {
        return hints;
    }

    /**
     * Retrieves the list of keys associated with this command.
     * @return an {@code ArrayList<String>} containing the keys associated with this command.
     */
    public ArrayList<String> getKeysList() {
        return keysList;
    }

    /**
     * Retrieves the description associated with this command definition.
     * @return a String representing the description of the command.
     */
    public String getDescription() {
        return description;
    }
}
