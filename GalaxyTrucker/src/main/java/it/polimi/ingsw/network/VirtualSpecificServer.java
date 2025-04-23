package it.polimi.ingsw.network;


import it.polimi.ingsw.messages.Message;

/**
 * Is the interface with which the Server communicates in order to call methods of the specific servers.
 * It is useful to mask all the other methods that the Server does not need.
 * @author Daniele Panza
 */
public interface VirtualSpecificServer {
    /**
     * Looks if the player is in one of the clients that are connected to this VirtualSpecificServer.
     * @param playerNickname the nickname of the player to be looked for
     * @return true if the player was found in this VirtualSpecificServer, false otherwise
     */
    boolean lookForPlayer(String playerNickname);

    /**
     * //DA DECIDERE
     * @param message //DA DECIDERE
     */
    void acceptMessageOutput(Message message);
}
