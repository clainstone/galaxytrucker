package it.polimi.ingsw.network.networkSocket;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.rmi.RemoteException;

public class SocketClientHandler {
    private BufferedReader reader;
    private PrintWriter writer;
    public SocketClientHandler(BufferedReader reader, PrintWriter writer){
        this.reader = reader;
        this.writer = writer;
    }
    public void runVirtualView() throws RemoteException {

    }
}
