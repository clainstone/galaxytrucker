package it.polimi.ingsw.view;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;

/**
 * Represents a functional interface for executing a specific action or behavior
 * within the context of the application's view logic.
 * Typical usages include:
 * - Updating the view model logic for rendering or user interface changes.
 * - Handling specific player actions or interactions in the view layer.
 * - Serving as default or fallback commands in cases where no specific actions are mapped.
 * See {@code LightPlayerState} class
 */
@java.lang.FunctionalInterface
public interface ViewCommand {
    void execute(String message) throws IOException;
}
