package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;
import java.util.HashMap;

public class SocketClientHandler {
    private String nickname;
    private ObjectMapper mapper = new ObjectMapper();
    private Server server;
    private BufferedReader reader;
    private PrintWriter writer;
    private VIrtualServerSocket serverSocket;
    private static Logger logger = LogManager.getLogger(SocketClientHandler.class);


    public SocketClientHandler(VIrtualServerSocket serverSocket, Server server, BufferedReader reader, PrintWriter writer){
        this.reader = reader;
        this.writer = writer;
        this.server = server;
        this.serverSocket = serverSocket;
    }
    public void runVirtualView() throws IOException {
        String line = null;
        line = reader.readLine();
        System.out.println(line);
        logger.debug("READ LINE PIETRO");
        InputCommand command = mapper.readValue(line, InputCommand.class);
        this.nickname = command.getSender();
        serverSocket.setPlayersMap(nickname, this);
        System.out.println("Nickname: " + nickname + " benvenuto, sei connesso al server!");
        if(command.getCommand().equals(CommandName.CONN)){
            synchronized (serverSocket) {
                serverSocket.getPlayers_map().put(nickname, this);
            }
        }
        server.executeRMICommand(command);
        while ((line = reader.readLine() )!= null){
            InputCommand command1 = mapper.readValue(line, InputCommand.class);
            if(command1.getCommand().equals(CommandName.DIS)){
                server.getSocketServer().disconnect(command1);
            }
            server.executeRMICommand(command1);
        }
    }

    public void updateViewModel(MessageBean messageBean) throws JsonProcessingException {
        String jsonString = mapper.writeValueAsString(messageBean);
        System.out.println(jsonString);
        writer.println(jsonString);
        writer.flush();
    }
}
