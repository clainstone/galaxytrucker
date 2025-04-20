package it.polimi.ingsw.network;

public class Server implements VirtualServer {
    //field ServerRMI (di tipo VirtualSpecificServer)
    //field ServerSocket (di tipo VirtualSpecificServer)
    //field LobbyController (riferimento al controller attuale, ovvero LobbyController)
    //NOTA!!! Va fatta una List<Controller>, e non un semplice field Controller (mappa di GameController e IDPartita)


    //costruttore
    //inizializza il LobbyController

    //listen() metodo che ascolta di continuo su OutBoundQueue e invia i messaggi ai client
    //con controllo su quale SERVER specifico andare ad eseguire.
    //ogni partita ha il suo thread in ascolto
    //si può fare che Server comunica con ServerSocket e ServerRMI allo stesso identico modo, tramite una interfaccia.
    //Per ognuno di loro ha solo bisogno del metodo acceptMessageOutput e lookForPlayer

    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)

    //getMap e altri metodi vari
}
