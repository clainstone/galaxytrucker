package it.polimi.ingsw.network;

import it.polimi.ingsw.messages.Message;

import java.util.concurrent.LinkedBlockingQueue;

public interface VirtualServer {
    void listen(LinkedBlockingQueue<Message> outboundQueue);

        //addGameController
    //listen()
}
