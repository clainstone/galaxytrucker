package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.rmi.RemoteException;
import java.util.HashMap;


public class SocketClientHandler {
    private String nickname;
    private Server server;
    private ObjectInputStream reader;
    private ObjectOutputStream writer;
    private VIrtualServerSocket serverSocket;

    /**
     * the SocketClientHandler class handles each client, it helps the server also to synchronize each player, it gets executed directly with the runVirtualView,
     * it's executed by a thread created inside SocketServer, and it's linked with a client.
     * @param serverSocket
     * @param server
     * @param reader
     * @param writer
     */
    public SocketClientHandler(VIrtualServerSocket serverSocket, Server server, ObjectInputStream reader, ObjectOutputStream writer){
        this.reader = reader;
        this.writer = writer;
        this.server = server;
        this.serverSocket = serverSocket;
    }

    /**
     * the runVirtualView Method waits for a command sent by the client linked, if the command si CONN then it updates the PlayersMap, synchronized with the SocketServer,
     * then the command will be sent to the server for the execution, after that it stays on listen for new commands, if the command is DIS then it just disconnects, if otherwise then the
     * command will be sent to the server again
     * @throws IOException
     */
    public void runVirtualView() throws IOException {
        InputCommand command = null;
        try {
            command = (InputCommand) reader.readObject();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        this.nickname = command.getSender();

        if(command.getCommand().equals(CommandName.CONN)){
            synchronized (serverSocket) {
                serverSocket.setPlayersMap(nickname, this);
            }
        }

        server.executeRMICommand(command);
        while (true){
            InputCommand command1 = new InputCommand();
            try {
                if (!((command1 = (InputCommand) reader.readObject() )!= null)) break;
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            if(command1.getCommand().equals(CommandName.DIS)){
                server.getSocketServer().disconnect(command1);
            }
            server.executeRMICommand(command1);
        }
    }

    /**
     * this method sends the MessageBean to the client linked with this istance and it will be processed by the client to update its model
     * @param messageBean
     * @throws IOException
     */
    public void updateViewModel(MessageBean messageBean) throws IOException {
        writer.writeObject(messageBean);
    }
}
