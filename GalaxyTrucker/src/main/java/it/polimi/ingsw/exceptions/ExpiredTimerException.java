package it.polimi.ingsw.exceptions;

public class ExpiredTimerException extends Exception {
    public ExpiredTimerException(String message) {
        super(message);
    }
}
