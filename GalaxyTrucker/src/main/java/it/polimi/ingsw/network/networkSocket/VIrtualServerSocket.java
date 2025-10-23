package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;
import java.util.HashMap;

public interface VIrtualServerSocket {
/*================================PUBBLIC METHODS AREA==================================*/
    void execute(InputCommand command);

    void connect(InputCommand command, SocketClientHandler client) throws IOException;

    void setPlayersMap(String nickname, SocketClientHandler socketClientHandler);

/*================================GETTERS AREA==================================*/
    HashMap<String, SocketClientHandler> getPlayers_map();
}
