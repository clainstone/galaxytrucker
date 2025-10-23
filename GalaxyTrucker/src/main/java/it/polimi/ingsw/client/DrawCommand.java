package it.polimi.ingsw.client;

/**
 * Represents a functional interface for defining and executing drawing-related commands
 * within the context of the application's client(draw) layer. A DrawCommand receives a command
 * as a String and performs the associated drawing or rendering action, returning
 * a result or status String. This is mainly used {@code DrawTUI} class
 */
@java.lang.FunctionalInterface
public interface DrawCommand {
/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Executes the specified command using the provided attributes for drawing or rendering
     * purposes within the application's client layer. The behavior of the method depends on
     * the implementation and the content of the provided attributes.
     *
     * @param attributes A String containing the attributes or parameters required to execute
     *                   the command. This NOT INCLUDE the command name that is removed from the
     *                   string before this call.
     * @return A String representing the result or status of the command execution. The exact
     * content and purpose of the return value depend on the specific implementation
     * and context of the drawing action.
     */
    public String execute(String attributes);
}
