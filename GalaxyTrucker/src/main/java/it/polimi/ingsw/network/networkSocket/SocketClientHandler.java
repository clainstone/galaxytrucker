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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;
import java.util.HashMap;

/**
 * HEYEYYYY, let's get straight to what RunVirtualView does: it waits for the clients to send the first command "CONN nickname", adds the nickname to the playersmap
 * and it executes the command from the BIG server through sever.executeRMIcommand(command), after that it waits again for the next commands that will come.
 * from the server and UpdateViewModel command will come and the Handler would send it right away to the client, but there's a twist:
 * SOCKETS CAN ONLY READ STRINGS!!!!!!!!!!!!!!!!!!!!!!
 * so what do we do? we serialize MESSAGES into STRINGS so that the client can then deserialize into MESSAGES and treat them as nothing happened
 *
 * AND WE got a problem right here, Jackson can't serialize the messagebean due to an unknown problem, AND WE NEED YOUUU TO SOLVE IT
 *
 * ROLL UP YOUR SLEEVES AND SOLVE IT, beacuse the guy that is actually in charge doesn't know how to do so but instead has the time to make these comments creative.
 */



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
        //mapper.registerModule(new Jdk8Module());
    }
    public void runVirtualView() throws IOException {
        String line = null;
        line = reader.readLine();

        InputCommand command = mapper.readValue(line, InputCommand.class);
        this.nickname = command.getSender();


        if(command.getCommand().equals(CommandName.CONN)){
            synchronized (serverSocket) {
                serverSocket.setPlayersMap(nickname, this);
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
