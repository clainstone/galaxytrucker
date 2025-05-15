package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.tui.TUIPlayerView;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class ClientSocket implements VirtualViewSocket{
    private final VIrtualServerSocket serverSocket;
    //private final TUIPlayerView playerView;
    private ObjectMapper mapper = new ObjectMapper();
    public String ip;
    private String nickname;
    public int port;
    public Socket socket;
    public InputStreamReader inputStream;
    public OutputStreamWriter outputStream;
    public ClientSocket(VIrtualServerSocket server, String SOCKET_IP, int SOCKET_PORT) throws IOException {
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
        this.serverSocket = server;
        this.socket = new Socket(ip, port);
        this.inputStream = new InputStreamReader(socket.getInputStream());
        this.outputStream = new OutputStreamWriter(socket.getOutputStream());
    }

    public ClientSocket(TUIPlayerView view, String SOCKET_IP, int SOCKET_PORT) throws IOException {
        //this.playerView = view;
        this.nickname = view.getNickname();
        this.serverSocket = null;//stil working on it
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
    }

    public void connect(InputCommand command) throws IOException {
        this.socket = new Socket(ip, port);
        this.inputStream = new InputStreamReader(socket.getInputStream());
        this.outputStream = new OutputStreamWriter(socket.getOutputStream());
        outputStream.write(nickname);

    }

    public void disconnect() throws IOException {
        socket.close();
        inputStream.close();
        outputStream.close();
    }
    @Override
    public void execute(InputCommand command) throws IOException {
        //qui parte la deserilizzazione del comando in string
        String jsonString = mapper.writeValueAsString(command);
        outputStream.write(jsonString);

    }
}
