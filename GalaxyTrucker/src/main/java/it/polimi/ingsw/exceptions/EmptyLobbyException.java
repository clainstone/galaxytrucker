package it.polimi.ingsw.exceptions;

/**
 * Thrown every time the last player left the Lobby.
 * It is used to signal to the LobbyController that the Lobby needs to be removed from the Map of active Lobbies.
 */
public class EmptyLobbyException extends RuntimeException {
    public EmptyLobbyException(String message) {
        super(message);
    }
}
