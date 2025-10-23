package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.client.LocalModelUpdater;
import it.polimi.ingsw.messages.InputCommand;

import java.io.IOException;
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

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor
     *
     * @param server it's the main server, it has all the common commands shared between RMI and Socket.
     * @throws RemoteException
     */
    public ClientRMI(VirtualServerRMI server) throws RemoteException {
        this.server = server;
        executor = Executors.newSingleThreadExecutor();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Connects the client to the server using the provided input command.
     *
     * @param command the input command containing the necessary information to establish the connection.
     * @throws RemoteException if a communication-related error occurs during the connection process.
     */
    public void connect(InputCommand command) throws RemoteException {
        this.server.connect(command, this);
    }

    /**
     * disconnection method, it sets the client disconnected attribute to true in order to step the pinging to the server, then executes the disconnection logic.
     *
     * @param inputCommand command of disconnection sent by the user.
     * @throws RemoteException
     */
    public void disconnect(InputCommand inputCommand) throws RemoteException {
        ClientDisconnected = true;
        this.server.disconnect(inputCommand);
    }

    /**
     * general execution method, it takes the input command and sends it directly to server to be processed correctly.
     *
     * @param command command sent by the user to be executed.
     * @throws RemoteException
     */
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
     * this method ping the server if the client is connected and in case of errors closes the client and stop the program.
     *
     * @throws RemoteException it's the exception thrown by the server in case it's unreachable.
     */
    public void pingserver() {
        while (!ClientDisconnected) {
            try {
                Thread.sleep(1000);
                this.server.pinned();
            } catch (RemoteException | InterruptedException e) {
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

    public void ping1() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Updates the client model with the provided message. This method submits
     * the update task to an executor service for asynchronous execution.
     *
     * @param message the {@link MessageBean} containing the data to update the client model
     * @throws RemoteException if there is a communication-related exception during the execution
     */
    @Override
    public void updateViewModel(MessageBean message) throws RemoteException {
        executor.submit(() -> {
            LocalModelUpdater.getInstance().update(message);
        });
    }

    /**
     * method used to represent the operation of pinging a player client.
     * it also starts a new thread the pings the server back {@link #pingserver()}
     *
     * @throws RemoteException if the player has not been reached
     */
    public void ping() {
        if (tmp) {
            tmp = false;
            Thread thread = new Thread(() -> {
                pingserver();
            });
            thread.start();
        }
    }
}
