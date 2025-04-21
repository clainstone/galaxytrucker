package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.network.networkrmi.ServerRMI;

import java.util.HashMap;
import java.util.Map;

public class Server implements VirtualServer {
    private VirtualSpecificServer serverRMI;
    private LobbyController lobbyController;

    //mappa con <String (nickname giocatore), Boolean (isInGame), GameController (inizialmente null, poi viene fissato dal LobbyController)>
    //per fare una mappa a 3 valori occorre creare una mappa a 2 valori, e il secondo farlo come una Entry con dentro gli altri 2 valori.
    private HashMap<String, Map.Entry<Boolean, GameController>> playersToControllers;

    public Server() {
        lobbyController = new LobbyController(this);
        serverRMI = new ServerRMI(this);
        playersToControllers = new HashMap<>();
    }

    //listen() metodo che ascolta di continuo su OutBoundQueue e invia i messaggi ai client
    //con controllo su quale SERVER specifico andare ad eseguire.
    //ogni partita ha il suo thread in ascolto
    //pure LobbyController ha il suo thread in ascolto
    //si può fare che Server comunica con ServerSocket e ServerRMI allo stesso identico modo, tramite una interfaccia.
    //Per ognuno di loro ha solo bisogno del metodo acceptMessageOutput e lookForPlayer

    //acceptMessageInput() metodo che prende un messaggio in input dal client e lo infila nella giusta InboundQueue (presa dalla
    //mappa tramite nickname o in quella del LobbyController)

    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)
}
