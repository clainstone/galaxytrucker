package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.ViewModelUpdater;
import it.polimi.ingsw.messages.InputCommand;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClientRMI extends UnicastRemoteObject implements VirtualViewRMI, Serializable {
    public static final String RESET = "\u001B[0m"; // Reset color
    public static final String RED = "\u001B[31m";
    private final VirtualServerRMI server;
    private ExecutorService executor;
    private boolean ClientDisconnected = false;
    private boolean tmp = true;

    public ClientRMI(VirtualServerRMI server) throws RemoteException {
        this.server = server;
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Connects the client to the server using the provided input command.
     *
     * @param command the input command containing the necessary information to establish the connection
     * @throws RemoteException if a communication-related error occurs during the connection process
     */
    public void connect(InputCommand command) throws RemoteException {
        this.server.connect(command, this);
    }

    public void disconnect(InputCommand inputCommand) throws RemoteException {
        ClientDisconnected = true;
        this.server.disconnect(inputCommand);
    }

    public synchronized void execute(InputCommand command) throws RemoteException {
        this.server.execute(command);
    }

    /**
     * Reconnects the client to the server using the provided input command.
     *
     * @param command the input command containing the necessary information to establish the reconnection
     * @throws RemoteException if a communication-related error occurs during the connection process
     */
    public void reconnect(InputCommand command) throws RemoteException {
        this.server.reconnect(command, this);
    }

    /**
     * Updates the client model with the provided message. This method submits
     * the update task to an executor service for asynchronous execution.
     *
     * @param message the {@link MessageBean} containing the data to update the client model
     * @throws RemoteException if there is a communication-related exception during the execution
     */
    @Override
    public void updateViewModel(MessageBean message) throws RemoteException {
        executor.submit(() -> {ViewModelUpdater.getInstance().update(message);});
    }
    public void pingserver(){
        while(!ClientDisconnected){
            try {
                this.server.pinned();
            } catch (RemoteException e) {
                System.err.println(RED + "connection lost, server not found" + RESET);
                System.err.println(RED + "RMI closed, exiting in 10 seconds" + RESET);
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e1) {
                    System.err.println(RED + "RMI closed, exiting in 10 seconds" + RESET);
                }
                System.exit(0);
            }
        }
    }
    public void setClientDisconnected(Boolean clientDisconnected) {
        this.ClientDisconnected = clientDisconnected;
    }
    /**
     * Empty method that represents the operation of pinging a player client
     *
     * @throws RemoteException if the player has not been reached
     */

    public void ping1() throws RemoteException{
    }

    public void ping() {
        if(tmp){
            tmp = false;
            Thread thread = new Thread(() -> {
                pingserver();
            });
            thread.start();
        }
    }
}
