package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.messages.InputCommand;

import java.rmi.RemoteException;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Is the interface with which the ClientControllerRMI communicates in order to call methods of the ServerRMI.
 * It is useful to mask all the other methods that the ClientControllerRMI does not need.
 * @author Daniele Panza
 */
public interface VirtualServerRMI {
    /**
     * Connects a client to this ServerRMI.
     * It also links the nickname of the player who the client represents with the client (inside this ServerRMI).
     * @param playerNickname the nickname of the player who the client represents
     * @param client the client to be connected
     * @throws RemoteException if there are some errors with the handling of the remote connection by RMI
     */
    void connect(String playerNickname, VirtualClientControllerRMI client) throws RemoteException, AlreadyPresentException;

    /**
     * Gives access to the LinkedBlockingQueue of InputMessages addressed towards the Model present in this Controller.
     * @return the LinkedBlockingQueue of InputMessages going towards the Model
     */
    LinkedBlockingQueue<InputCommand> getInboundQueue();

}
