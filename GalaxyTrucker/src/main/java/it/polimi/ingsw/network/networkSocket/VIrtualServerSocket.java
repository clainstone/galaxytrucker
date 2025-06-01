package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;
import java.util.HashMap;

public interface VIrtualServerSocket {
    void execute(InputCommand command);

    void connect(InputCommand command, SocketClientHandler client) throws IOException;

    HashMap<String, SocketClientHandler> getPlayers_map();

    void setPlayersMap(String nickname, SocketClientHandler socketClientHandler);
}
