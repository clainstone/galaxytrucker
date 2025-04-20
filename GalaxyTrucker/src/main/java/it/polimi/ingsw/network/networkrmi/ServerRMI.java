package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.network.VirtualSpecificServer;

public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {
    //field List<VirtualClientControllerRMI> clients (NOTA: mi sa che si può ottimizzare per le molteplici partite)
    //mappa con anche nickname giocatori
    //field Server

    //ogni GameController e ogni Lobby ha i suoi Inbound e Outbound Queue. Altrimenti creerebbe problemi. ad es:
    //listen() di un GameController potrebbe rimuovere dalla InboundQueue il messaggio rivolto a un altro GameController.
    //per risolvere, acceptMessage di ServerRMI controlla a quale GameController far andare il messaggio (guardando dalla mappa
    //di GameController e IDPartita) e lo inserisce nella corretta InBoundQueue. Per quanto riguarda la OutboundQueue,
    //invece, ogni volta che se ne viene a creare una (che sia nel GameController, o nella Lobby) viene fatto partire
    //un thread apposta che esegue listen() di ServerRMI su quella OutBoundQueue.
    //va messa una inboundqueue e una outbound queue nel LobbyController, altrimenti come fa ad arrivare lì il comando
    //per la creazione di una nuova Lobby?


    //costruttore

    //connect metodo che connette un ClientControllerRMI

    //acceptMessageInput() metodo che prende un messaggio in input dal client e lo infila nella giusta InboundQueue (presa dal
    //Server grosso tramite ID partita o Lobby)

    //acceptMessageOutput() metodo chiamato dal Server grosso quando ha trovato il player destinatario dentro ServerRMI.
    //questo metodo guarda il messaggio che "si vuole inviare" e chiama i giusti metodi remoti tramite RMI su
    //ClientControllerRMI

    //lookForPlayer metodo che cerca se un determinato giocatore è nella lista dei clients (VirtualControllerRMI)

}
