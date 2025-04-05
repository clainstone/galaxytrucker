package it.polimi.ingsw.exceptions;

/**
 * This exception is thrown every time the caller is trying to accede to an adiacent component of a component that is
 * placed on the physical side of the ShipGrid, there is nothing to do with OUT_OF_BONDS AssemblyError
 */
public class OutOfBoundException extends Exception {
    public OutOfBoundException(String message) {
        super(message);
    }
}
