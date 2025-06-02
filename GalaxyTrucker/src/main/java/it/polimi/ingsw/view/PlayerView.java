package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.network.networkSocket.ClientSocket;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public interface PlayerView {
    public void updateViewModel(MessageBean message);
    public void printOut(String message);
    public void sendCommand(InputCommand command) throws IOException;
    public Draw getDrawer();
    public String getNickname();
    public void disconnectFromServerRMI(InputCommand command) throws RemoteException;
    public void transition(PlayerStateName playerStateName);
    public void createRMIClient()throws RemoteException, NotBoundException;
    public void createSocketCLient() throws IOException;
    public void setNickname(String nickname);
    public void setNetworkTechnology(NetworkTechnology network);
    public void connect(InputCommand command) throws IOException;
    public void disconnect(InputCommand command) throws IOException;
    public void reconnect(InputCommand command) throws IOException;
    public PlayerStateName getPlayerState();
    public ClientSocket getClientSocket();
   public void setRemoteCommandRegistry(CommandRegistry commandRegistry);
   public ViewModel getViewModel();

}
