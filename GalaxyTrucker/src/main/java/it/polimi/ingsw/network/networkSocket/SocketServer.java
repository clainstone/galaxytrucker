package it.polimi.ingsw.network.networkSocket;

import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.networkrmi.VirtualViewRMI;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class SocketServer implements VIrtualServerSocket {
    private ConcurrentHashMap<String, VirtualViewSocket> viewMap;
    private Server server;
    private List<SocketClientHandler> clients = new ArrayList<>();
    private ServerSocket listenSocket;
    private InputStreamReader Reader;
    private OutputStreamWriter Writer;
    public SocketServer(Server server, int port) throws IOException {
        this.server = server;
        this.listenSocket = new ServerSocket(port);
        run();
    }

    private void run() throws IOException {
        Socket clientSocket = null;
        while ((clientSocket = this.listenSocket.accept()) != null) {
            InputStreamReader socketRx = new InputStreamReader(clientSocket.getInputStream());
            OutputStreamWriter socketTx = new OutputStreamWriter(clientSocket.getOutputStream());

            SocketClientHandler handler = new SocketClientHandler(server, new BufferedReader(socketRx), new PrintWriter(socketTx));

            synchronized (this.clients) {
                clients.add(handler);
            }

            new Thread(() -> {
                try {
                    handler.runVirtualView();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } // una volta che il thread finisce runVirtualView vuol dire che il client è stato chiuso
                  // avrebbe senso quindi chiudere anche il server, però magari si vuole tenerlo comunque acceso
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

    @Override
    public void connect(InputCommand command) throws IOException{ //it should be unused but i'll check
        String sender = command.getSender();
        Socket socket = this.listenSocket.accept();
        this.Reader = new InputStreamReader(socket.getInputStream());
        this.Writer = new OutputStreamWriter(socket.getOutputStream());
    }

    @Override
    public void execute(InputCommand command) {

    }
}
