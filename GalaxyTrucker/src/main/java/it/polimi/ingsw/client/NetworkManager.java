package it.polimi.ingsw.client;

import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.network.networkSocket.ClientSocket;
import it.polimi.ingsw.network.networkrmi.ClientRMI;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Manages the type of connection chosen by the user.
 * The user can choose between two types of connection, RMI or Socket, which then get used to pass information from the client to the server and vice versa.
 *
 * @Author Alessandro Palliccia
 */
public class NetworkManager {
    private final String serverIp;
    private final int serverPort;
    private final ClientController clientController;
    private ClientRMI clientRMI;
    private ClientSocket clientSocket;
    private NetworkTechnology networkTechnology;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     *
     * @param ip               the ip address of the machine hosting the game's {@link it.polimi.ingsw.network.Server}
     * @param port             the port used for broadcast by the <code>Server</code>
     * @param clientController the controller containing the little bit of logic needed for the client to function properly
     */
    public NetworkManager(String ip, int port, ClientController clientController) {
        this.serverIp = ip;
        this.serverPort = port;
        this.clientController = clientController;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * updates the networkTehcnology if asked, it updates the localRegistry for RMI and creates {@link ClientRMI}
     * otherwise it would create {@link ClientSocket}
     *
     * @param networkTechnology
     * @throws IOException
     * @throws NotBoundException
     */
    public void updateNetworkTechnology(NetworkTechnology networkTechnology) throws IOException, NotBoundException {
        this.networkTechnology = networkTechnology;
        if (networkTechnology == NetworkTechnology.RMI) {

            Registry registry = LocateRegistry.getRegistry(serverIp, serverPort);
            String RMI_SERVER_NAME = "Server";
            VirtualServerRMI server = (VirtualServerRMI) registry.lookup(RMI_SERVER_NAME);
            clientRMI = new ClientRMI(server);

        } else if (networkTechnology == NetworkTechnology.SOCKET) {
            clientSocket = new ClientSocket(clientController, serverIp, serverPort);
        }

    }

    /**
     * connects the user to the server based on his networkTechnology
     *
     * @param command connection command
     * @throws IOException
     * @throws NotBoundException
     * @throws InterruptedException
     */
    public void connect(InputCommand command) throws IOException, NotBoundException, InterruptedException {
        switch (networkTechnology) {
            case RMI -> clientRMI.connect(command);
            case SOCKET -> clientSocket.connect(command);
        }
    }

    /**
     * reconnects the user only if it was disconnected before and its based on the NetworkTechnoly chosen right before the reconnection
     * with {@link ClientRMI#reconnect(InputCommand)} or {@link ClientSocket#reconnect(InputCommand)}
     *
     * @param command
     * @throws IOException
     * @throws NotBoundException
     */
    public void reconnect(InputCommand command) throws IOException, NotBoundException {
        switch (networkTechnology) {
            case RMI -> clientRMI.reconnect(command);
            case SOCKET -> clientSocket.reconnect(command);
        }
    }

    /**
     * executes a general inputcommand sent by the user with {@link ClientRMI#execute(InputCommand)} or {@link ClientSocket#execute(InputCommand)}
     *
     * @param inputCommand
     * @throws IOException
     * @throws NotBoundException
     */
    public void execute(InputCommand inputCommand) throws IOException, NotBoundException {
        switch (networkTechnology) {
            case RMI -> clientRMI.execute(inputCommand);
            case SOCKET -> clientSocket.execute(inputCommand);
        }
    }

    /**
     * disconnect the user from the server using {@link ClientRMI#disconnect(InputCommand)} or {@link ClientSocket#disconnect(InputCommand)}
     *
     * @param command
     * @throws IOException
     * @throws NotBoundException
     */
    public void disconnect(InputCommand command) throws IOException, NotBoundException {
        switch (networkTechnology) {
            case RMI -> clientRMI.disconnect(command);
            case SOCKET -> clientSocket.disconnect(command);
        }
    }

}
