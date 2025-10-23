package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * Thrown every time the caller tries to insert an Object in a collection that is full, with the maximum size of the
 * collection being developer-defined, and not strictly embedded in the collection.
 */
public class CollectionSizeLimitExceeded extends Exception {
/*================================CONSTRUCTORS AREA==================================*/
    public CollectionSizeLimitExceeded(String message) {
        super(message);
    }
}