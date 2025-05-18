package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.view.tui.CommandName;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;

public class SocketClientHandler {
    private String nickname;
    private ObjectMapper mapper = new ObjectMapper();
    private Server server;
    private BufferedReader reader;
    private PrintWriter writer;
    public SocketClientHandler(Server server, BufferedReader reader, PrintWriter writer){
        this.reader = reader;
        this.writer = writer;
        this.server = server;
    }
    public void runVirtualView() throws IOException {
        System.out.println("Connecting to server...");
        String line = null;
        System.out.println("Connected to server...");
        line = reader.readLine();
        System.out.println("Connected to server...");
        InputCommand command = mapper.readValue(line, InputCommand.class);
        System.out.println("Command: " + command);
        this.nickname = command.getSender();
        System.out.println("Nickname: " + nickname + "benvenuto, sei connesso al server!");
        while ((line = reader.readLine() )!= null){
            InputCommand command1 = mapper.readValue(line, InputCommand.class);
            if(command1.getCommand().equals(CommandName.DIS)){
                server.getSocketServer().disconnect(command1);
            }
            server.executeRMICommand(command1);
        }
    }
    public String getNickname() {
        return nickname;
    }

    public void updateViewModel(MessageBean messageBean) throws JsonProcessingException {
        String jsonString = mapper.writeValueAsString(messageBean);
        writer.write(jsonString);
    }
}
