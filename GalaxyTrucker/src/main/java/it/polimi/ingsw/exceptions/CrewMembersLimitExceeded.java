package it.polimi.ingsw.exceptions;

/**
 * JAVADOC CHECKED(temp note)
 * This exception is thrown every time the caller tries to insert new CrewMembers in a Cabin that is already full.
 */
public class CrewMembersLimitExceeded extends RuntimeException {
    public CrewMembersLimitExceeded(String message) {
        super(message);
    }
}