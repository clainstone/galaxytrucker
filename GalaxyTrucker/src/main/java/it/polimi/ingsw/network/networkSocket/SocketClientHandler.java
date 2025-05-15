package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;

public class SocketClientHandler {
    private ObjectMapper mapper = new ObjectMapper();
    private Server server;
    private String nickname;
    private BufferedReader reader;
    private PrintWriter writer;
    public SocketClientHandler(Server server, BufferedReader reader, PrintWriter writer){
        this.reader = reader;
        this.writer = writer;
        this.server = server;
    }
    public void runVirtualView() throws IOException {
        String line = null;
        line = reader.readLine();
        InputCommand command = mapper.readValue(line, InputCommand.class);
        System.out.println("Nickname: " + command.getSender() + "benvenuto, sei connesso al server!");
        while ((line = reader.readLine() )!= null){
            InputCommand command1 = mapper.readValue(line, InputCommand.class);
            server.executeRMICommand(command1);
        }
    }
}
