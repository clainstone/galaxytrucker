package it.polimi.ingsw.view;

/**
 * Represents a functional interface for defining and executing drawing-related commands
 * within the context of the application's view(draw) layer. A DrawCommand receives a command
 * as a String and performs the associated drawing or rendering action, returning
 * a result or status String. This is mainly used {@code DrawTUI} class
 */
@java.lang.FunctionalInterface
public interface DrawCommand {
    public String execute(String command);
}
