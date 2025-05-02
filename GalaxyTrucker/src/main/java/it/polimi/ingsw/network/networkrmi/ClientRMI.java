package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.PlayerView;

import java.rmi.RemoteException;
import java.util.function.Consumer;

public class ClientRMI implements VirtualViewRMI {
    private PlayerView playerView;
    private VirtualServerRMI server;

    public ClientRMI(VirtualServerRMI server) {
        this.server = server;
    }

    public void connect(InputCommand command) throws RemoteException {
        this.server.connect(command, this);
    }

    public void disconnect(InputCommand inputCommand) throws RemoteException {
        this.server.disconnect(inputCommand);
    }

    public void execute(InputCommand command) throws RemoteException {
        this.server.execute(command);
    }

    @Override
    public void updateViewModel(MessageBean message) throws RemoteException {
        playerView.updateViewModel(message);
    }
}
