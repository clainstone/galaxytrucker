package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

public interface VirtualViewSocket {
    public void execute(InputCommand command);
}
