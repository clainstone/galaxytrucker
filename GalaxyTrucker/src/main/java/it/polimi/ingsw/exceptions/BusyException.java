package it.polimi.ingsw.exceptions;

/**
 * Thrown when an operation cannot be performed because the target resource or entity is currently busy.
 */
public class BusyException extends Exception {
    public BusyException(String message) {
        super(message);
    }
}
