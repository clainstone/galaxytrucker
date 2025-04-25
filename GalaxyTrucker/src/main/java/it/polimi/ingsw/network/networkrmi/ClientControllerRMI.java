package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.network.VirtualClientController;
import it.polimi.ingsw.network.VirtualView;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;

/**
 * Controller that manages the logic behind the Client.
 * It uses RMI to communicate with the Server.
 * @author Daniele Panza
 */
public class ClientControllerRMI extends UnicastRemoteObject implements VirtualClientControllerRMI, VirtualClientController {
    private HashMap<String, Command> commandMap;
    private VirtualServerRMI serverRMI;
    private Game localGame;
    private String playerNickname;
    private VirtualView view;

    /**
     * Class constructor.
     * @param playerNickname the nickname of the player who is communicating through this Controller
     * @param serverRMI the VirtualServerRMI that this ClientControllerRMI is communicating to
     * @throws RemoteException if there are some errors with the handling of the remote connection by RMI
     */
    public ClientControllerRMI(String playerNickname, VirtualServerRMI serverRMI, VirtualView view) throws RemoteException {
        this.serverRMI = serverRMI;
        this.playerNickname = playerNickname;
        commandMap = new HashMap<>();
        this.view = view;
    }

    /**
     * Connects this ClientControllerRMI to the ServerRMI
     * @throws RemoteException if there are some errors with the handling of the remote connection by RMI
     */
    public void run() throws RemoteException {
        try {
            serverRMI.connect(playerNickname, this);
        } catch (AlreadyPresentException e) {
            view.displayPrompt(e.getMessage());
        }
    }

    //metodo mostraPrompt per passare alla view la stringa da mostrare al giocatore
    //per ora immagino sia una stringa (anche perché lo è in caso di errori o prompt), ma molto probabilmente potrebbe
    //essere necessario poter mostrare qualcosa di più complesso

    //metodo mostraAView che mostra un oggetto (una parte del model locale) al giocatore

    //metodo per passare al server i comandi che non so gestire (li fa aggiungere alla inboundqueue)

    //aggiornaLocalGame (metodo che esegue le lambda per aggiornare il model locale)

    //aggiornaMappaComandi

    //acceptmessageview, metodo che viene chiamato dal client per passare un messaggio verso il server (viene prima elaborato
    //in base alla mappa dei comandi presente in this controller)

    //getNicknamePlayer serve al server per poter controllare di star chiamando i metodi sul Client giusto
}
