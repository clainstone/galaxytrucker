package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;

public class ClientSocket implements VirtualViewSocket{
    private final VIrtualServerSocket serverSocket;
    public String ip;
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

    public ClientSocket(String SOCKET_IP, int SOCKET_PORT) throws IOException {
        this.serverSocket = null;//stil working on it
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
    }

    public void connect(InputCommand command) throws IOException {
        this.socket = new Socket(ip, port);
        this.inputStream = new InputStreamReader(socket.getInputStream());
        this.outputStream = new OutputStreamWriter(socket.getOutputStream());
    }

    public void disconnect() throws IOException {
        socket.close();
        inputStream.close();
        outputStream.close();
    }
    @Override
    public void execute(InputCommand command) {
    }
}
