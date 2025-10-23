package it.polimi.ingsw.client;

import java.io.Serializable;

/**
 * Represents the definition of a command within the application's client layer.
 * A command definition includes the name of the command, its usage hints, and
 * the list of keys or parameters associated with it.
 * This class is designed to encapsulate all the metadata required for defining
 * a command, making it easier to manage and reference commands within the system,
 * such as in a command registry.
 */
public class CommandDefinition implements Serializable {
    private CommandName name;
    private String description;
    private String hints;

/*================================CONSTRUCTORS AREA==================================*/
    public CommandDefinition() {
        // Costruttore vuoto richiesto da Jackson
    }

    public CommandDefinition(CommandName name, String hints, String description) {
        this.name = name;
        this.hints = hints;

        this.description = description;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the name of the command associated with this command definition.
     *
     * @return the {@code CommandName} of this command definition.
     */
    public CommandName getName() {
        return name;
    }

    /**
     * Retrieves the usage hints associated with this command definition.
     *
     * @return a String representing the usage hints for the command.
     */
    public String getHints() {
        return hints;
    }

    /**
     * Retrieves the description associated with this command definition.
     *
     * @return a String representing the description of the command.
     */
    public String getDescription() {
        return description;
    }
}
