package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.MessageBean;

import java.rmi.RemoteException;

public interface PlayerView {
    public void updateViewModel(MessageBean message);
}
