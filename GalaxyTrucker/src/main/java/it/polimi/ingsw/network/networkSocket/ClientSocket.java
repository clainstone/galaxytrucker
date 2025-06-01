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
 * this class creates the socket client and manages the client's data, each time it stays on listen when connected and each time it updates the User model when needed.
 * the update is done through a serialization of the message received from the server
 *
 */


public class ClientSocket implements VirtualViewSocket {
    private ExecutorService executor;
    private PlayerView playerView;
    private ObjectMapper mapper = new ObjectMapper();
    public String ip;
    private String nickname;
    public int port;
    public Socket socket;
    public ObjectOutputStream writer;
    public ObjectInputStream receiver;

    /**
     * ClientSocket constructor,it creates the socket and sets the server's IP and the port which will be used,
     * it also creates the writer and the receiver stream, both useful to send and receive data from the server
     * @param view
     * @param SOCKET_IP
     * @param SOCKET_PORT
     * @throws IOException
     */

    public ClientSocket(TUIPlayerView view, String SOCKET_IP, int SOCKET_PORT) throws IOException {

        this.playerView = view;

        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
        this.socket = new Socket(ip, port);
        this.writer = new ObjectOutputStream(socket.getOutputStream());
        this.receiver = new ObjectInputStream(socket.getInputStream());
        executor = Executors.newSingleThreadExecutor();

    }

    /**
     * the connect method is called in the server class, it creates a new thread that puts the client listen, and it will stay on listen
     * util the server response is poisoned, while another process executes the command CONN
     * @param command
     * @throws IOException
     */
    public void connect(InputCommand command) throws IOException {

        Thread T = new Thread(()-> {
            try {
                listen();
            } catch (ClassNotFoundException | IOException e) {
                throw new RuntimeException(e);
            }
        });
        T.start();
        //listen();
        execute(command);
    }

    /**
     * after receiving the DIS command, it gets processed and then we close each Input stream, Output Stream and the client
     * @param command
     * @throws IOException
     */
    public void disconnect(InputCommand command) throws IOException {
        writer.writeObject(command);
        socket.close();
        writer.close();
        receiver.close();
    }

    /**
     * nickname getter, is useful to take tracks of the player inside the game
     * @return  nickname
     */

    public String getNickname() {
        return nickname;
    }

    /**
     * the execute methods return to server the command just typed by the player
     * @param command
     * @throws IOException
     */
    @Override
    public void execute(InputCommand command) throws IOException {
        writer.writeObject(command);
    }

    /**
     * the listen method stays on listen for every message from the server, it breaks only if the server response is poisoned,
     * so if the server receives a DIS command
     * @throws IOException
     * @throws ClassNotFoundException
     */
    public void listen() throws IOException, ClassNotFoundException {
        MessageBean serverResponse;
        while ((serverResponse = (MessageBean) receiver.readObject()) != null) {
            if(serverResponse.getPoison()!=null && serverResponse.getPoison() == Boolean.TRUE){
                break;
            }
            updateViewModel(serverResponse);
        }
    }

    /**
     * the UpdateViewModel is used to update the Client Model with the MessageBean sent by the server
     * it gets serialized withe the standard serialization method provided by java
     * @param message
     * @throws RemoteException
     */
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
