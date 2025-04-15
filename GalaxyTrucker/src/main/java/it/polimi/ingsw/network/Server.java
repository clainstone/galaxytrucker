package it.polimi.ingsw.network;

public class Server implements VirtualServer {
    //field ServerRMI
    //field ServerSocket
    //field Controller (riferimento al controller attuale, ovvero LobbyController)
    //NOTA!!! Va fatta una List<Controller>, e non un semplice field Controller (mappa di GameController e IDPartita)


    //costruttore
    //inizializza il LobbyController

    //listenOutput metodo che ascolta di continuo su OutBoundQueue e invia i messaggi ai client
    //con controllo su quale SERVER specifico andare ad eseguire.
    //ogni partita ha il suo thread in ascolto

    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)

    //getMap e altri metodi vari
}
