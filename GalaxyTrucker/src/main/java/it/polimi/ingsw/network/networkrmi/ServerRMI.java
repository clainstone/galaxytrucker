package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.network.VirtualSpecificServer;

import java.util.HashMap;
import java.util.Map;

public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {
    //field List<VirtualClientControllerRMI> clients (NOTA: mi sa che si può ottimizzare per le molteplici partite)
    //mappa con anche nickname giocatori

    //inbounqueue
    //field Server


    //costruttore

    //connect metodo che connette un ClientControllerRMI

    //listen() ascolta in input

    //acceptMessageOutput() metodo chiamato dal Server grosso quando ha trovato il player destinatario dentro ServerRMI.
    //questo metodo guarda il messaggio che "si vuole inviare" e chiama i giusti metodi remoti tramite RMI su
    //ClientControllerRMI

    //lookForPlayer metodo che cerca se un determinato giocatore è nella lista dei clients (VirtualControllerRMI)

}
