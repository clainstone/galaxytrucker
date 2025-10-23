package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Is the interface with which the ServerRMI communicates in order to call methods of the ClientControllerRMI.
 * It is useful to mask all the other methods that the ServerRMI does not need.
 *
 * @author Daniele Panza
 */
public interface VirtualViewRMI extends Remote {

/*================================PUBBLIC METHODS AREA==================================*/
    public void updateViewModel(MessageBean message) throws RemoteException;

    public void ping() throws RemoteException;
}
