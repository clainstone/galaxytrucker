package it.polimi.ingsw.client;

import java.io.IOException;

/**
 * Represents a functional interface for executing a specific action or behavior
 * within the context of the application's client logic.
 * Typical usages include:
 * - Updating the client model logic for rendering or user interface changes.
 * - Handling specific player actions or interactions in the client layer.
 * - Serving as default or fallback commands in cases where no specific actions are mapped.
 * See {@code TUIClientController} class
 */
@java.lang.FunctionalInterface
public interface ViewCommand {
/*================================PUBBLIC METHODS AREA==================================*/
    void execute(String message) throws IOException;
}
