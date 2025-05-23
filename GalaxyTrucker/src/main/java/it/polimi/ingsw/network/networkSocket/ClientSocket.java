package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.PlayerView;
import it.polimi.ingsw.view.tui.CommandName;
import it.polimi.ingsw.view.tui.TUIPlayerView;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BUT WHAT ABOUT THE CLIENT SOCKET, if you're starting reading from here, I suggest returning from the socket server, since this is the order I am writing with
 * well this class is a bit of a mess it has 4 constructs, 3 of them are unused, WHY NOT DELETING THEM?, beacuse you never know, also the listen method is useless.
 *
 * we only use 4 methods here, the most important is execute(command), very simple, takes a command, serializes it, sends it back to the server(which was waiting for that command),
 * wait for the MessageUpdate from the server, so the client deserializes it and call UpdateViewModel
 *
 * HOPE THESE FEW COMMENTS HELPED THE READER TO UNDERSTAND THE SOCKET'S WORLD, IF STILL IN DOUBT AND NEED SOME MORE INFORMATION DON'T BE AFRAID TO ASK ;)
 */



public class ClientSocket implements VirtualViewSocket{
    //private final VIrtualServerSocket serverSocket;
    //private final TUIPlayerView playerView;
    private ExecutorService executor;
    private PlayerView playerView;
    private ObjectMapper mapper = new ObjectMapper();
    public String ip;
    private String nickname;
    public int port;
    public Socket socket;
    public BufferedWriter writer;
    public BufferedReader receiver;
    public ClientSocket(VIrtualServerSocket server, String SOCKET_IP, int SOCKET_PORT) throws IOException {
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
        //this.serverSocket = server;
        this.socket = new Socket(ip, port);
        //this.inputStream = new InputStreamReader(socket.getInputStream());
        //this.outputStream = new OutputStreamWriter(socket.getOutputStream());
        //this.reader = new BufferedReader(inputStream);
    }

    public ClientSocket(Socket socket) throws IOException {
        this.ip = socket.getInetAddress().getHostAddress();
        this.port = socket.getPort();
        //this.inputStream = new InputStreamReader(socket.getInputStream());
        //this.outputStream = new OutputStreamWriter(socket.getOutputStream());
        //this.reader = new BufferedReader(inputStream);
    }

    public ClientSocket(TUIPlayerView view, String SOCKET_IP, int SOCKET_PORT) throws IOException {
        //mapper.registerModule(new Jdk8Module());
        this.playerView = view;
        //this.serverSocket = null;//stil working on it
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
        this.socket = new Socket(ip, port);
        this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        this.receiver = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        executor = Executors.newSingleThreadExecutor();
        //this.nickname = view.getNickname();
    }

    public ClientSocket(){}

    public void connect(InputCommand command) throws IOException {
        /*
        this.socket = new Socket(ip, port);
        this.inputStream = new InputStreamReader(socket.getInputStream());
        this.outputStream = new OutputStreamWriter(socket.getOutputStream());
        this.reader = new BufferedReader(inputStream);
        */

        Thread T = new Thread(()-> {
            try {
                listen();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        T.start();
        //listen();
        execute(command);
    }

    public void disconnect(InputCommand command) throws IOException {
        String jsonString = mapper.writeValueAsString(command);
        writer.write(jsonString);
        socket.close();
        writer.close();
        receiver.close();
    }

    public String getNickname() {
        return nickname;
    }


    @Override
    public void execute(InputCommand command) throws IOException {
        //qui parte la deserilizzazione del comando in string
        String jsonString = mapper.writeValueAsString(command);
        writer.write(jsonString);
        writer.newLine();
        writer.flush();
    }


    public void listen() throws IOException {
        String serverResponse;
        while ((serverResponse = receiver.readLine()) != null) {  // Blocks until server sends data
            MessageBean message = mapper.readValue(serverResponse, MessageBean.class);
            if(message.getPoison() == Boolean.TRUE){
                break;
            }
            updateViewModel(message);
        }
    }

    public void updateViewModel(MessageBean message) throws RemoteException {
        try {
            String jsonString = mapper.writeValueAsString(message);
            System.out.println(jsonString);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        executor.submit(() -> {playerView.updateViewModel(message);});
    }
}
