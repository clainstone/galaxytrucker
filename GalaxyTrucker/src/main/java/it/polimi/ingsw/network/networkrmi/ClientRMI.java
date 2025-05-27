package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.view.PlayerView;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;

public class ClientRMI extends UnicastRemoteObject implements VirtualViewRMI, Serializable {
    private final PlayerView playerView;
    private final VirtualServerRMI server;
    private ExecutorService executor;

    public ClientRMI(VirtualServerRMI server, PlayerView playerView) throws RemoteException {
        this.server = server;
        this.playerView = playerView;
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Connects the client to the server using the provided input command.
     * @param command the input command containing the necessary information to establish the connection
     * @throws RemoteException if a communication-related error occurs during the connection process
     */
    public void connect(InputCommand command) throws RemoteException {
        this.server.connect(command, this);
    }

    public void disconnect(InputCommand inputCommand) throws RemoteException {
        this.server.disconnect(inputCommand);
    }

    public synchronized void execute(InputCommand command) throws RemoteException {
        this.server.execute(command);
    }

    /**
     * Reconnects the client to the server using the provided input command.
     * @param command the input command containing the necessary information to establish the reconnection
     * @throws RemoteException if a communication-related error occurs during the connection process
     */
    public void reconnect(InputCommand command) throws RemoteException {
        this.server.reconnect(command, this);
    }

    /**
     * Updates the view model with the provided message. This method submits
     * the update task to an executor service for asynchronous execution.
     * @param message the {@link MessageBean} containing the data to update the view model
     * @throws RemoteException if there is a communication-related exception during the execution
     */
    @Override
    public void updateViewModel(MessageBean message) throws RemoteException {
        executor.submit(() -> {playerView.updateViewModel(message);});
    }

    /**
     * Empty method that represents the operation of pinging a player client
     * @throws RemoteException if the player has not been reached
     */
    public void ping() throws RemoteException {

    }
}
