package it.polimi.ingsw.view.tui;

//nota: occorre avere la view come file diverso dal ClientController (a differenza dell'esempio della tutor) perché
//il giocatore può scegliere se usare RMI o socket (e quindi, quale ClientController usare

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.network.networkSocket.ClientSocket;
import it.polimi.ingsw.network.networkSocket.SocketServer;
import it.polimi.ingsw.network.networkSocket.VIrtualServerSocket;
import it.polimi.ingsw.network.networkrmi.ClientRMI;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;
import it.polimi.ingsw.view.*;
import it.polimi.ingsw.view.lightplayerstate.LightPlayerState;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * Communicates directly with the player.
 * It does so by displaying outputs and by taking in input Strings, and by passing them to the network module in order to be correctly processed.
 *
 * @author Alessandro Palliccia
 */
public class TUIPlayerView implements PlayerView {

    private String nickname;

    //Contiene metodi per creare le stringhe da stampare a schermo : ad esempio la ship, ship + playerHand
    private final Draw drawTui;

    //Rappresenta la versione locale del playerState del server, si occupa di gestire i comandi possibili eseguibili dal player
    private LightPlayerState lightPlayerState;

    //Model locale
    private ViewModel localGame;

    //Istanza del serverRMI
    private ClientRMI clientRMI;

    private ClientSocket clientSocket;

    private NetworkTechnology network;

    private String lastPromptArrivedFromServer;

    public static void main(String[] args) throws IOException {
        new TUIPlayerView();
    }

    public TUIPlayerView() throws IOException {
        localGame = new ViewModel();
        drawTui = new DrawTUI(localGame, this);
        drawTui.drawStart();
        lightPlayerState = new LightPlayerState(this);
        runCli();
    }

    private void runCli() throws IOException {
        Scanner scan = new Scanner(System.in);
        while (true) {
            String string = scan.nextLine();
            synchronized (this) {
                lightPlayerState.acceptCommand(string);
            }
        }
    }

    /**
     * Updates the view model based on the provided {@link MessageBean} instance.
     * This method delegates the update operation to a {@code ViewModelUpdater}.
     * This method is synchronized on the local ViewModel.
     *
     * @param message the {@code MessageBean} object containing the necessary data to update the view model
     */
    @Override
    public void updateViewModel(MessageBean message) {
        new ViewModelUpdater(this, localGame, message, lightPlayerState).update();
    }

    /**
     * Prints the provided message to the standard output.
     *
     * @param message the message to be printed
     */
    @Override
    public void printOut(String message) {
        System.out.println(message);
    }


    /**
     * Sends a command to the server using the appropriate network technology.
     * If the current network technology is RMI, the method sends the command via
     * Remote Method Invocation. Otherwise, it uses a socket-based communication.
     *
     * @param command the {@code InputCommand} instance containing the details of the command
     *                to be sent to the server.
     * @throws RemoteException if an error occurs during the RMI execution.
     */
    public void sendCommand(InputCommand command) throws IOException {
        if(network!=null) {
            if (network.equals(NetworkTechnology.RMI)) executeRMICommand(command);
            else executeSocketCommand(command);
        }
        else lightPlayerState.showError("You are not connected to the server");
    }

    @Override
    public void connect(InputCommand command) throws IOException, RemoteException {
        if(network!=null) {
            if (network.equals(NetworkTechnology.RMI)) connectToServerRMI(command);
            else connectToSocket(command);
        }
        else lightPlayerState.showError("You are not connected to the server");
    }

    @Override
    public void reconnect(InputCommand command) throws IOException {
        if(network!=null) {
            if (network.equals(NetworkTechnology.RMI)) reconnectToServerRMI(command);
            else reconnectToSocket(command);
        }
        else lightPlayerState.showError("You are not connected to the server");
    }


    @Override
    public void disconnect(InputCommand command) throws IOException {
        if(network!=null) {
            if (network.equals(NetworkTechnology.RMI)) disconnectFromServerRMI(command);
            else disconnectFromSocket(command);
        }
        else lightPlayerState.showError("You are not connected to the server");
    }

    @Override
    public PlayerStateName getPlayerState() {
        return lightPlayerState.getPlayerStateName();
    }



    /**
     * Establishes a connection to the server using RMI
     * This method delegates the connection operation to the {@code clientRMI} instance.
     *
     * @param command the {@code InputCommand} instance containing the details
     *                necessary to initiate the connection with the server.
     * @throws RemoteException if a communication error occurs during the RMI interaction.
     */
    private void connectToServerRMI(InputCommand command) throws RemoteException {
        clientRMI.connect(command);
    }

    public void disconnectFromServerRMI(InputCommand command) throws RemoteException {
        clientRMI.disconnect(command);
    }

    private void executeRMICommand(InputCommand command) throws RemoteException {
        clientRMI.execute(command);
    }

    private void reconnectToServerRMI(InputCommand command) throws RemoteException{
        clientRMI.reconnect(command);
    }

    public void connectToSocket(InputCommand command) throws IOException {
        clientSocket.connect(command);
    }

    public void disconnectFromSocket(InputCommand command) throws IOException {
        clientSocket.disconnect(command);
    }

    private void executeSocketCommand(InputCommand command) throws IOException {
        clientSocket.execute(command);
    }
    public void reconnectToSocket(InputCommand command) throws IOException {
        clientSocket.connect(command);
    }

    /**
     * Transitions the player's state to the specified {@link PlayerStateName}.
     * @param playerStateName the new state to which the player is transitioning
     */
    public void transition(PlayerStateName playerStateName) {
        lightPlayerState.setPlayerStateName(playerStateName);
    }


    /**
     * Creates an RMI client connection to a remote server.
     * This method sets up an RMI registry connection and locates a remote server object
     * using the server name. Once the server is found, it initializes a new ClientRMI instance
     * to handle interactions with the remote server.
     *
     * @throws RemoteException   if a communication error occurs during the RMI connection setup.
     * @throws NotBoundException if the specified server name is not bound in the RMI registry.
     */

    public void createSocketCLient() throws IOException {
        String SOCKET_IP = "127.0.0.1";
        int SOCKET_PORT = 1235;
        /*
        SocketServer server = new SocketServer(SOCKET_PORT);
        VIrtualServerSocket virtualServer = (VIrtualServerSocket)server;
         */
        /*
        Socket serverSocket = new Socket(SOCKET_IP, SOCKET_PORT);
        InputStreamReader socketRx = new InputStreamReader(serverSocket.getInputStream());
        OutputStreamWriter socketTx = new OutputStreamWriter(serverSocket.getOutputStream());
         */
        System.out.println("Connecting to " + SOCKET_IP + ":" + SOCKET_PORT);
        clientSocket = new ClientSocket(this, SOCKET_IP, SOCKET_PORT);
    }

    public void createRMIClient() throws RemoteException, NotBoundException {
        String RMI_IP = "127.0.0.1";
        int RMI_REGISTRY_PORT = 1234;
        Registry registry = LocateRegistry.getRegistry(RMI_IP, RMI_REGISTRY_PORT);
        String RMI_SERVER_NAME = "Server";
        VirtualServerRMI server = (VirtualServerRMI) registry.lookup(RMI_SERVER_NAME);
        clientRMI = new ClientRMI(server, this);
    }

    public ClientSocket getClientSocket() {
        return clientSocket;
    }

    @Override
    public Draw getDrawer() {
        return drawTui;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }

    public String getLastPromptArrivedFromServer() {
        return lastPromptArrivedFromServer;
    }

    /**
     * Sets the network technology to be used for communication by this player view.
     */
    public void setNetworkTechnology(NetworkTechnology network) {
        this.network = network;
    }

    /**
     * Sets the remote command registry for the player view. Delegates the operation
     * to the lightPlayerState instance
     * @param commandRegistry the {@code CommandRegistry} instance to be set
     *                        as the remote command registry.
     */
    public void setRemoteCommandRegistry(CommandRegistry commandRegistry){
        lightPlayerState.setRemoteCommandRegistry(commandRegistry);
    }

    public ViewModel getViewModel() {
        return localGame;
    }

}
