package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;

public interface VIrtualServerSocket {
    void connect(InputCommand command) throws IOException;

    void execute(InputCommand command);
}
