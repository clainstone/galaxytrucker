package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.messages.InputCommand;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Is the interface with which the ClientControllerRMI communicates in order to call methods of the ServerRMI.
 * It is useful to mask all the other methods that the ClientControllerRMI does not need.
 *
 * @author Daniele Panza
 */
public interface VirtualServerRMI extends Remote {


/*================================PUBBLIC METHODS AREA==================================*/
    void connect(InputCommand inputCommand, VirtualViewRMI client) throws RemoteException;

    void disconnect(InputCommand inputCommand) throws RemoteException;

    void execute(InputCommand inputCommand) throws RemoteException;

    void reconnect(InputCommand inputCommand, VirtualViewRMI client) throws RemoteException;

    void pinned() throws RemoteException;
}
