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
    /*
    Example : SET_COMPONENT_AT (x,y)
     */
    private final String hints;
    /**
     * A list of keys associated with the command. Every {@code InputCommand} got an attributes map.
     */
    private final ArrayList<String> keysList;

    public CommandDefinition(CommandName name, String hints, ArrayList<String> keysList) {
        this.name = name;
        this.hints = hints;
        this.keysList = keysList;
    }

    public CommandName getName() {
        return name;
    }

    public String getHints() {
        return hints;
    }

    public ArrayList<String> getKeysList() {
        return keysList;
    }
}
