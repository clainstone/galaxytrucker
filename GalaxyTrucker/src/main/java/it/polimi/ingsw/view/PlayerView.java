package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;

import java.rmi.RemoteException;

public interface PlayerView {
    public void updateViewModel(MessageBean message);
    public void printOut(String message);
    public void sendCommand(InputCommand command) throws RemoteException;
    public Draw getDrawer();
    public String getNickname();
    public void disconnectFromServerRMI(InputCommand command) throws RemoteException;
    public String getLastPromptArrivedFromServer();
    public void setLastPromptArrivedFromServer(String lastPromptArrivedFromServer);
}
