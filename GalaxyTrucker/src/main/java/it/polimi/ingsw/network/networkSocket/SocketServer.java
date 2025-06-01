package it.polimi.ingsw.network.networkSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.networkrmi.ServerRMI;
import it.polimi.ingsw.network.networkrmi.VirtualViewRMI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class SocketServer implements VIrtualServerSocket {
    private ArrayList<String>nick_of_players;
    private Server server;
    private Object lock2 = new Object();
    private Object lock = new Object();
    private HashMap<String, SocketClientHandler> players_map;
    private List<SocketClientHandler> clients = new ArrayList<>();
    private ServerSocket listenSocket;
    private ConcurrentHashMap<String, ExecutorService> executorsMap;
    private HashMap<String, SocketClientHandler>Map_of_clients_handler;
    private static final Logger logger = LogManager.getLogger(ServerRMI.class);

    /**
     * the SocketServer constructor creates the ServerSocket, the PlayersMap and the nick_of_Players in the game
     * @param server
     * @param port
     * @throws IOException
     */
    public SocketServer(Server server, int port) throws IOException {
        this.executorsMap = new ConcurrentHashMap<>();
        this.players_map = new HashMap<>();
        this.server = server;
        this.listenSocket = new ServerSocket(port);
        nick_of_players = new ArrayList<>();
    }

    /**
     * the run method is a method called inside the SOCKET setup and it creates the Reader and the Writer Stream of the server and the SocketClientHandler each time
     * a client Socket tries to connect with the server
     * then it creates a new thread that executes the handler.runVirtualView() method that handles the client just accepted.
     * @throws IOException
     */
    public void run() throws IOException {
        Socket clientSocket = null;

        while ((clientSocket = this.listenSocket.accept()) != null) {
            ObjectInputStream Reader = new ObjectInputStream(clientSocket.getInputStream());
            ObjectOutputStream Writer = new ObjectOutputStream(clientSocket.getOutputStream());
            SocketClientHandler handler = new SocketClientHandler(this, server, Reader, Writer);
            new Thread(() -> {
                try {
                    handler.runVirtualView();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

    /**
     * the connect method is executed when the Client command is CONN and creates a new thread that makes the command processed by the server only if the nickname has never been inserted before
     * @param command
     * @throws IOException
     */
    @Override
    public void connect(InputCommand command) throws IOException{
        boolean found = false;
        /*every player is associated with a single thread executor, that maintains an internal queue to handle
           submitted tasks
           */
        String sender = command.getSender();
        logger.debug("Nickname not taken");

        synchronized (lock) {
            if(nick_of_players.contains(sender)) {
                found = true;
            }
            else {
                nick_of_players.add(sender);
                //Assign an executor to this player
                executorsMap.put(sender, Executors.newSingleThreadExecutor());
                ExecutorService myExecutor = executorsMap.get(sender);
                myExecutor.execute(() -> {
                    try {
                        server.executeRMICommand(command);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        if(found) handleInvalidName(command);
    }

    /**
     * this method is called when the client sends the DIS command and it removes the nickplayer associated with the command just sent
     * @param command
     * @throws IOException
     */
    public void disconnect(InputCommand command) throws IOException {
        String Client = command.getSender();
        synchronized (lock) {
            SocketClientHandler handler = players_map.get(Client);
            //If client is null means that another thread removed it.
            if (handler != null) {
                ExecutorService myExecutor = executorsMap.get(Client);
                if (myExecutor != null) {
                    myExecutor.execute(() -> {
                        //sends a disconnection command inside the controller
                        try {
                            server.executeRMICommand(command);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            }
        }
    }

    public HashMap<String, SocketClientHandler> getPlayers_map() {
        return players_map;
    }

    /**
     * setter method for the PlayerMap, it is executed inside the handler when the player sends the CONN command and it updates the players_map with the Client's nickname and the handler associated
     * @param nickname
     * @param socketClientHandler
     */
    @Override
    public void setPlayersMap(String nickname, SocketClientHandler socketClientHandler) {
        players_map.put(nickname, socketClientHandler);
    }

    private void handleInvalidName(InputCommand inputCommand) throws IOException{
        String nickname = inputCommand.getSender();
        MessageBean messageBean = new MessageBean(nickname);
        messageBean.setPrompt("Invalid nickname, is already taken. Please try again.");
        messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NICKNAME);
        try {
            Map_of_clients_handler.get(inputCommand.getSender()).updateViewModel(messageBean);
            logger.debug(nickname + " is an invalid nickname");
        } catch (IOException e) {
            logger.debug("A player chosen an already taken nickname, then crashed");
        }
    }

    /**
     * this method searchs for a nickname inside the PlayersMap, if found it returns true, false otherwise
     * @param nickname
     * @return
     */
    public boolean lookforPlayer(String nickname){
        synchronized (lock){
            return players_map.containsKey(nickname);
        }
    }

    /**
     * sendUpdate sends the MessageBean to the client that will be used to update the Model
     * @param messageBean
     * @throws IOException
     */
    public void sendUpdate(MessageBean messageBean) {

        // Check if the message is a poison pill or a disconnect instruction.
        if (messageBean.getPoison() != null && messageBean.getPoison() || messageBean.getDisconnect() != null && messageBean.getDisconnect()) {

            // Player is being disconnected either by a poison pill or an explicit disconnect.
            String nickname = messageBean.getReceiver();


            SocketClientHandler handler = null;
            messageBean.setPlayerStateName(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY);
            messageBean.setPrompt("You have been disconnected from Socket server");
            synchronized (lock) {

                handler = findVirtualViewForReceiver(messageBean.getReceiver());

                // Remove the client from an active map.
                players_map.remove(nickname);

                //Removes the executor from the map only if the player needs to be disconnected permanently(poison)
                if (messageBean.getPoison() != null && messageBean.getPoison()) {
                    ExecutorService myExecutor = executorsMap.get(nickname);
                    executorsMap.remove(nickname);
                    nick_of_players.remove(nickname);
                    if (myExecutor != null) myExecutor.shutdownNow();
                }
            }
            // If the client's view was found, send the disconnection message.
            if (handler != null) {
                try {
                    handler.updateViewModel(messageBean);
                } catch (RemoteException e) {

                    //No further crash handling is needed
                    logger.debug(e);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            } else logger.debug("VirtualView is null");
        } else {

            // This is a regular update message.
            SocketClientHandler handler;
            synchronized (lock) {
                handler = findVirtualViewForReceiver(messageBean.getReceiver());
            }
            if (handler != null) {
                try {
                    handler.updateViewModel(messageBean);
                } catch (RemoteException e) {
                    // If sending fails, the client has crashed.
                    //No further crash handling is needed, this task is executed by the PingThread
                    logger.debug("Player not found in the view map");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
    private SocketClientHandler findVirtualViewForReceiver(String receiver) {
        return players_map.getOrDefault(receiver, null);
    }
    /*
    public void sendUpdate(MessageBean messageBean) throws IOException {
        synchronized (lock2){
            String receiver = messageBean.getReceiver();
            players_map.get(receiver).updateViewModel(messageBean);
        }
    }

     */

    @Override
    public void execute(InputCommand command) {

    }
}
