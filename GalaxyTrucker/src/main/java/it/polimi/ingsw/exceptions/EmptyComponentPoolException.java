package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller is trying to uncover a covered component from the ComponentPool while
 * the pool of covered tiles is empty.
 */
public class EmptyComponentPoolException extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public EmptyComponentPoolException() {
        super("The component pool is empty");
    }
}