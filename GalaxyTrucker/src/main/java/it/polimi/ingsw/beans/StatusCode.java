package it.polimi.ingsw.beans;

import java.io.Serializable;

/**
 * Represents a status code for responses or operations.
 */
public enum StatusCode implements Serializable {
    /**
     * Indicates that an operation was successful or a request was handled without errors.
     */
    OK,
    /**
     * Indicates that a request was malformed or could not be understood by the server/recipient.
     */
    BAD_REQUEST
}
