package it.polimi.ingsw.network;


/**
 * Is the interface with which the Server communicates in order to call methods of the specific servers.
 * It is useful to mask all the other methods that the Server does not need.
 *
 * @author Daniele Panza
 */
public interface VirtualSpecificServer {
/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Looks if the player is in one of the clients that are connected to this VirtualSpecificServer.
     *
     * @param playerNickname the nickname of the player to be looked for
     * @return true if the player was found in this VirtualSpecificServer, false otherwise
     */
    boolean lookForPlayer(String playerNickname);
}
