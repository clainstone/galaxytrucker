package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;

public interface VirtualViewSocket {
    public void execute(InputCommand command) throws IOException;

}
