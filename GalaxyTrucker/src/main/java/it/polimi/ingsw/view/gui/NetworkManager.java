package it.polimi.ingsw.view.gui;

public class NetworkManager {

    private final String serverIp;
    private final int serverPort;

    public NetworkManager(String ip, int port) {
        this.serverIp = ip;
        this.serverPort = port;
    }
}
