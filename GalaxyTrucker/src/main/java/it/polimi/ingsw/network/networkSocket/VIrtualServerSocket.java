package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;
import java.util.HashMap;

public interface VIrtualServerSocket {
    void connect(InputCommand command) throws IOException;
    void execute(InputCommand command);

    HashMap<String, SocketClientHandler> getPlayers_map();

    void setPlayersMap(String nickname, SocketClientHandler socketClientHandler);
}
