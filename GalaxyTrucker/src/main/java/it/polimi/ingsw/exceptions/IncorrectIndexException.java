package it.polimi.ingsw.exceptions;

/**
 * not useful- same use as IndexOutOfBoundsException
 */
public class IncorrectIndexException extends RuntimeException {
  public IncorrectIndexException(String message) {
    super(message);
  }
}
