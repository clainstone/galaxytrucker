package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.VirtualSpecificServer;

import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Is the specific server that manages messages coming from and to the Clients that use RMI.
 * @author Daniele Panza
 */
public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {

    @Override
    public boolean lookForPlayer(String playerNickname) {
        return false;
    }

    @Override
    public void connect(String playerNickname, VirtualClientControllerRMI client) throws RemoteException, AlreadyPresentException {

    }

    @Override
    public LinkedBlockingQueue<InputCommand> getInboundQueue() {
        return null;
    }
}
