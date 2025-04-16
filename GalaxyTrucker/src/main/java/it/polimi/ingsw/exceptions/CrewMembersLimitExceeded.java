package it.polimi.ingsw.exceptions;

public class CrewMembersLimitExceeded extends RuntimeException {
    public CrewMembersLimitExceeded(String message) {
        super(message);
    }
}
