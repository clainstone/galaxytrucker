package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.view.PlayerView;

import java.rmi.RemoteException;

public class ClientRMI implements VirtualViewRMI {
    private PlayerView playerView;

    @Override
    public void updateViewModel(MessageBean message) throws RemoteException {
        playerView.updateViewModel(message);
    }
}
