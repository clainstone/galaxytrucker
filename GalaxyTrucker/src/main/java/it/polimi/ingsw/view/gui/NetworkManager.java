package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.network.networkSocket.ClientSocket;
import it.polimi.ingsw.network.networkrmi.ClientRMI;
import it.polimi.ingsw.network.networkrmi.VirtualServerRMI;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.rmi.AccessException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class NetworkManager {

    private final String serverIp;
    private final int serverPort;

    private ClientRMI clientRMI;
    private ClientSocket clientSocket;



    private NetworkTechnology networkTechnology;

    public NetworkManager(String ip, int port) {
        this.serverIp = ip;
        this.serverPort = port;
    }

    public void updateNetworkTechnology(NetworkTechnology networkTechnology){
        this.networkTechnology = networkTechnology;
        if(networkTechnology == NetworkTechnology.RMI) {
            try {
                Registry registry = LocateRegistry.getRegistry(serverIp, serverPort);
                String RMI_SERVER_NAME = "Server";
                VirtualServerRMI server = (VirtualServerRMI) registry.lookup(RMI_SERVER_NAME);
                //clientRMI = new ClientRMI(server, this);
            }
            catch (RemoteException e){
              GameClientController.notifyError(LogUtils.get(EventType.SERVER_ERROR));
            }
            catch (NotBoundException e){
                GameClientController.notifyError(LogUtils.get(EventType.SERVER_OFFLINE));
            }
        }
    }

}
