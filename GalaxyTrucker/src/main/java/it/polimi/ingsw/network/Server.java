package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.networkrmi.ServerRMI;

import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Is the main server that manages messages coming from and to the Clients.
 * It actually does not implement any kind of network code (as in RMI or Socket), but instead creates two specific servers, from which it receives the inputs, and to which it sends the outputs.
 * @author Daniele Panza
 */

public class Server implements VirtualServer {

/*
    @Override
    public void listen(LinkedBlockingQueue<Message> outboundQueue) {

    }

    @Override
    public void addGameController(GameController gameController, LinkedList<String> playerNicknames) {

    }
    */
}