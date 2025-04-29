package it.polimi.ingsw.controller;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.lobby.LobbyExecutor;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.VirtualServer;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Controller that manages the logic behind the Lobbies.
 * @author Daniele Panza
 */
public class LobbyController implements Controller {

    @Override
    public LinkedBlockingQueue<InputCommand> getInboundQueue() {
        return null;
    }
}
