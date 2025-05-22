package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.networkrmi.ServerRMI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SocketServer is a class which creates the serversocket(listenSocket), the players_map that enables a direct link between the client and its handler
 * the objet lock is only used for synchronization.
 * HOW SOCKET WORKS IN BRIF: basically we got two sockets, one acts like a server while the other one is a client.
 * BOTH client and Server have a ByfferedReader and a BufferedWriter, one is used to read information coming in while the other to write information.
 * but don't worry about that in this code, beacuse this SocketServer will write and read information only from the SocketClientHandler;
 * BUT WHAT IS EXACTLY THIS SocketClientHanlder, well since is hard to handle more than one client at the same time, our Tutors came out with this brilliant idea,
 * they decided that for each client joning the game a thread would start and run RunVirtualView.
 * BUT WHAT DOES IT DO????
 * GO CHECK OUT COMMENTS INSIDE THE SocketClientHandler Class
 *
 */




public class SocketServer implements VIrtualServerSocket {
    //private ConcurrentHashMap<String, VirtualViewSocket> nick_of_players;
    private ArrayList<String>nick_of_players;
    private Server server;
    private Object lock = new Object();
    private HashMap<String, SocketClientHandler> players_map;
    private List<SocketClientHandler> clients = new ArrayList<>();
    private ServerSocket listenSocket;
    private InputStreamReader Reader;
    private OutputStreamWriter Writer;
    private ConcurrentHashMap<String, ExecutorService> executorsMap;
    private HashMap<String, SocketClientHandler>Map_of_clients_handler;
    private static final Logger logger = LogManager.getLogger(ServerRMI.class);

    public SocketServer(Server server, int port) throws IOException {
        this.players_map = new HashMap<>();
        this.server = server;
        this.listenSocket = new ServerSocket(port);
        nick_of_players = new ArrayList<>();
        System.out.println("Listening on port " + port);
        //run();
    }

    public void run() throws IOException {
        Socket clientSocket = null;

        while ((clientSocket = this.listenSocket.accept()) != null) {
            System.out.println("Accepted connection from " + clientSocket.getRemoteSocketAddress());
            InputStreamReader Reader = new InputStreamReader(clientSocket.getInputStream());
            OutputStreamWriter Writer = new OutputStreamWriter(clientSocket.getOutputStream());
            SocketClientHandler handler = new SocketClientHandler(this, server, new BufferedReader(Reader), new PrintWriter(Writer));
            System.out.println("dammi un secondino");
            synchronized (this.clients) {
                //players_map.put(handler.getNickname(), handler);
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
       /*
        String sender = command.getSender();
        Socket socket = this.listenSocket.accept();
        this.Reader = new InputStreamReader(socket.getInputStream());
        this.Writer = new OutputStreamWriter(socket.getOutputStream());
        */
        boolean found = false;
        /*every player is associated with a single thread executor, that maintains an internal queue to handle
           submitted tasks
           */
        String sender = command.getSender();

        //Lookup for duplicate name in main server and in this server.
        logger.debug("Nickname not taken");

        synchronized (lock) {
            if(nick_of_players.contains(sender)) {
                found = true;
            }
            else {
                nick_of_players.add(sender);
                //Assign an executor to this player
                executorsMap.put(command.getSender(), Executors.newSingleThreadExecutor());
                ExecutorService myExecutor = executorsMap.get(sender);
                myExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(command);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        if(found) handleInvalidName(command);
    }

    public void disconnect(InputCommand command) throws IOException{
        synchronized (this.clients) {
              nick_of_players.remove(command.getSender());
        }
    }

    public HashMap<String, SocketClientHandler> getPlayers_map() {
        return players_map;
    }

    @Override
    public void setPlayersMap(String nickname, SocketClientHandler socketClientHandler) {
        players_map.put(nickname, socketClientHandler);
    }

    private void handleInvalidName(InputCommand inputCommand) throws JsonProcessingException {
        String nickname = inputCommand.getSender();
        MessageBean messageBean = new MessageBean(nickname);
        messageBean.setPrompt("Invalid nickname, is already taken. Please try again.");

        //Set again the state on the client.
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
        try {
            Map_of_clients_handler.get(inputCommand.getSender()).updateViewModel(messageBean);
            logger.debug(nickname + " is an invalid nickname");
        } catch (JsonProcessingException e) {//this could be wrong, it needs to get checked
            logger.debug("A player chosen an already taken nickname, then crashed");
        }
    }

    public boolean lookforPlayer(String nickname){
        synchronized (lock){
            return players_map.containsKey(nickname);
        }
    }

    public void sendUpdate(MessageBean messageBean) throws JsonProcessingException {
        synchronized (lock){
            String receiver = messageBean.getReceiver();
            System.out.println(players_map.get(receiver));
            players_map.get(receiver).updateViewModel(messageBean);
        }
    }

    @Override
    public void execute(InputCommand command) {

    }
}
