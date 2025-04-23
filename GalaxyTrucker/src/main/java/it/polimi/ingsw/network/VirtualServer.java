package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.messages.Message;

import java.util.LinkedList;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Is the interface with which the LobbyController communicates in order to call methods of the Server.
 * It is useful to mask all the other methods that the LobbyController does not need.
 * @author Daniele Panza
 */
public interface VirtualServer {
    void listen(LinkedBlockingQueue<Message> outboundQueue);
    void addGameController(GameController gameController, LinkedList<String> playerNicknames);
}
