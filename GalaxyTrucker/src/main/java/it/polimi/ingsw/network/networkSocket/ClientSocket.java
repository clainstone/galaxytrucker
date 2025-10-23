package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.ClientController;
import it.polimi.ingsw.client.LocalModelUpdater;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.rmi.RemoteException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * this class creates the socket client and manages the client's data, each time it stays on listen when connected and each time it updates the User model when needed.
 * the update is done through a serialization of the message received from the server.
 */
public class ClientSocket implements VirtualViewSocket {
    public static final String RESET = "\u001B[0m"; // Reset color
    public static final String RED = "\u001B[31m";
    private PlayerState currentPlayerState;
    private String ip;
    private int port;
    private Socket socket;
    private ObjectOutputStream writer;
    private ObjectInputStream receiver;
    private ExecutorService executor;
    private ObjectMapper mapper = new ObjectMapper();
    private String nickname;
    private ClientController clientController;
    private MessageBean messageBean;
    private boolean serverClosed;
    private boolean isDisconnected;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * ClientSocket constructor,it creates the socket and sets the server's IP and the port which will be used,
     * it also creates the writer and the receiver stream, both useful to send and receive data from the server
     *
     * @param SOCKET_IP   this host's ip
     * @param SOCKET_PORT broadcast port used
     * @throws IOException
     */
    public ClientSocket(ClientController controller, String SOCKET_IP, int SOCKET_PORT) throws IOException {
        this.clientController = controller;
        this.ip = SOCKET_IP;
        this.port = SOCKET_PORT;
        this.socket = new Socket(ip, port + 1);
        this.writer = new ObjectOutputStream(socket.getOutputStream());
        this.receiver = new ObjectInputStream(socket.getInputStream());
        executor = Executors.newSingleThreadExecutor();
        Thread T = new Thread(() -> {
            try {
                listen();
            } catch (ClassNotFoundException e) {
                System.err.println("Class not found");
            } catch (IOException e) {
                if (!isDisconnected) {
                    try {
                        //Windows compatibility
                        if (System.getProperty("os.name").contains("Windows")) {
                            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                        }
                        //Unix-like compatibility
                        else {
                            new ProcessBuilder("clear").inheritIO().start().waitFor();
                            new ProcessBuilder("clear").inheritIO().start().waitFor();
                        }
                    } catch (IOException | InterruptedException e1) {

                        System.err.println("Errore durante la pulizia della console: " + e1.getMessage());
                    }
                    serverClosed = true;
                    System.err.println(RED + "connection lost, server not found" + RESET);
                    close();
                    executor.shutdown();
                    System.err.println(RED + "Socket closed, exiting in 10 seconds" + RESET);
                    try {
                        Thread.sleep(10000);
                    } catch (InterruptedException e1) {
                        System.err.println(RED + "Socket closed, exiting in 10 seconds" + RESET);
                    }
                    System.exit(0);
                }
            }
        });
        T.start();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * the connect method is called in the server class, it creates a new thread that puts the client listen, and it will stay on listen
     * util the server response is poisoned, while another process executes the command CONN
     *
     * @param command command of connection sent by the player
     * @throws IOException
     */
    public void connect(InputCommand command) throws IOException {
        nickname = command.getSender();
        execute(command);
    }

    /**
     * this method allows the player to reconnect to the game after being disconnected or crashed.
     * it sets the player nickname in order to update che client's nickname.
     *
     * @param command command of recconnection sent by the player
     * @throws IOException
     */
    public void reconnect(InputCommand command) throws IOException {
        nickname = command.getSender();
        execute(command);
    }

    /**
     * after receiving the DIS command, the player's nickname is set on the command, it gets executed and processed by the server.
     *
     * @param command
     * @throws IOException
     */
    public void disconnect(InputCommand command) throws IOException {
        command.setSender(nickname);
        execute(command);

    }

    /**
     * the listen method stays on listen for every message from the server, it breaks only if the server response is poisoned,
     * so if the server receives a DIS command
     *
     * @throws IOException
     * @throws ClassNotFoundException
     */
    public void listen() throws IOException, ClassNotFoundException {
        MessageBean serverResponse;
        while ((serverResponse = (MessageBean) receiver.readObject()) != null) {
            if (serverResponse.getPoison() != null && serverResponse.getPoison() || serverResponse.getDisconnect() != null && serverResponse.getDisconnect()) {
                isDisconnected = true;
                socket.close();
                writer.close();
                receiver.close();
            }
            updateViewModel(serverResponse);
        }
    }

    /**
     * closure of socket and its streams of input and output.
     *
     * @throws IOException
     */
    public void close() {
        try {
            socket.close();
            receiver.close();
            writer.close();
        } catch (IOException e) {
            System.out.println("Encountered an error while closing the socket");
        }
    }

    /**
     * the UpdateViewModel is used to update the Client Model with the MessageBean sent by the server
     * it gets serialized with the standard serialization method provided by java
     *
     * @param message message containing all the information needed to update the Player's data
     * @throws RemoteException
     */
    public void updateViewModel(MessageBean message) throws RemoteException {
        if (!serverClosed) {
            executor.submit(() -> {
                LocalModelUpdater.getInstance().update(message);
            });
        } else {
            System.err.println(RED + "Socket closed, exiting in 10 seconds" + RESET);
        }
    }

/*================================GETTERS AREA==================================*/
    /**
     * nickname getter, is useful to take tracks of the player inside the game
     *
     * @return nickname
     */
    public String getNickname() {
        return nickname;
    }

/*================================NOT PUBBLIC METHODS AREA==================================*/
    /**
     * sets an Error message if not being able to update the model
     *
     * @param prompt the message to be sent
     */
    protected void sendErrorMessage(String prompt) {
        try {
            messageBean.setPrompt(prompt);
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            updateViewModel(messageBean);
        } catch (RemoteException e) {
            System.err.println("Encountered an error while sending the error message, client is closing");
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * the execute methods return to server the command just typed by the player
     *
     * @param command
     * @throws IOException
     */
    @Override
    public void execute(InputCommand command) throws IOException {
        command.setSender(nickname);
        try {
            writer.writeObject(command);
        } catch (SocketException e) {
            System.err.println(RED + "the Server has been closed, the program will be closed" + RESET);
        }
    }
}
