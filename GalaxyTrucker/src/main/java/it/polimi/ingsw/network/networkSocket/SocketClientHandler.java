package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * the socket client handler is a class created from the socket server to handle multiple clients
 * it has a references to the server and through I/O stream is able to transmit messages from the server to the client and vice versa.
 * in case of crash or disconnection from the client the execution is directly handled here.
 */
public class SocketClientHandler {
    private final Server server;
    private final ObjectInputStream reader;
    private final ObjectOutputStream writer;
    private final VIrtualServerSocket serverSocket;
    private String nickname;
    private boolean triestodisconnect = false;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * the SocketClientHandler class handles each client, it helps the server also to synchronize each player, it gets executed directly with the runVirtualView,
     * it's executed by a thread created inside SocketServer, and it's linked with a client.
     *
     * @param serverSocket it's the socket server required that created the client handler.
     * @param server       it's the main server, it has all the common commands shared between RMI and Socket.
     * @param reader       it's the input stream created by the socket server and is used to read the datas sent by the Socket server
     * @param writer       it's the output stream created by the socket server and serves to send the datas to the client.
     */
    public SocketClientHandler(VIrtualServerSocket serverSocket, Server server, ObjectInputStream reader, ObjectOutputStream writer) {
        this.reader = reader;
        this.writer = writer;
        this.server = server;
        this.serverSocket = serverSocket;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * the runVirtualView Method waits for a command sent by the client linked, if the command si CONN then it updates the PlayersMap, synchronized with the SocketServer,
     * then the command will be sent to the server for the execution, after that it stays on listen for new commands, if the command is DIS then it just disconnects, if otherwise then the
     * command will be sent to the server again.
     *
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

        if (command.getCommand().equals(CommandName.CONN)) {
            synchronized (serverSocket) {
                //serverSocket.setPlayersMap(nickname, this);
                triestodisconnect = false;
                serverSocket.connect(command, this);
            }
        } else if (command.getCommand().equals(CommandName.RECONN)) {
            synchronized (serverSocket) {
                //serverSocket.setPlayersMap(nickname, this);
                triestodisconnect = false;
                server.getSocketServer().reconnect(command, this);
            }
        }

        //server.executeCommand(command);
        while (true) {
            InputCommand command1 = new InputCommand();
            try {
                if ((command1 = (InputCommand) reader.readObject()) == null) break;
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
            nickname = command1.getSender();
            switch (command1.getCommand()) {
                case CommandName.RECONN:

                    synchronized (serverSocket) {
                        triestodisconnect = false;
                        server.getSocketServer().reconnect(command1, this);
                    }
                    break;
                case CommandName.CONN:

                    synchronized (serverSocket) {
                        triestodisconnect = false;
                        serverSocket.connect(command1, this);
                    }
                    break;
                case CommandName.DIS:
                    triestodisconnect = true;
                    server.getSocketServer().disconnect(command1);
                    break;
                default:
                    server.executeCommand(command1);
                    break;
            }
        }
    }

    /**
     * Sends a command to the controller associated with the client that crashed to notify it that.
     * For example, if a player crashes when he is participating in an active game, the controller activates
     * the "automatic mode" for that player.
     */
    public void handleCrash() {

        InputCommand inputCommand = new InputCommand();
        inputCommand.setSender(nickname);
        inputCommand.setCommand(CommandName.DIS);
        try {
            server.executeCommand(inputCommand);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }


    /**
     * this method sends the MessageBean to the client linked with this instance, and it will be processed by the client to update its model.
     *
     * @param messageBean
     * @throws IOException
     */
    public void updateViewModel(MessageBean messageBean) throws IOException {
        writer.writeObject(messageBean);
    }

/*================================GETTERS AREA==================================*/
    public String getNickname() {
        return nickname;
    }

    public boolean getTriestodisconnect() {
        return triestodisconnect;
    }
}
