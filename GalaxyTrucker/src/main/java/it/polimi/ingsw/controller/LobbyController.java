package it.polimi.ingsw.controller;

import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.network.VirtualServer;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.concurrent.LinkedBlockingQueue;

public class LobbyController implements Controller {
    private final LinkedBlockingQueue<Message> outboundQueue;
    private final LinkedBlockingQueue<InputMessage> inboundQueue;
    private VirtualServer server;

    //Mappa con i nickname (String) e le corrispettive lobbies (Lobby)
    private HashMap<String, Lobby> playerToLobby;
    private LinkedList<Lobby> activeLobbies;

    /**
     * Class constructor.
     * @param server the Server with that LobbyController uses to communicates with the clients
     */
    public LobbyController(VirtualServer server) {
        this.server = server;
        outboundQueue = new LinkedBlockingQueue<>();
        inboundQueue = new LinkedBlockingQueue<>();
        playerToLobby = new HashMap<>();
        activeLobbies = new LinkedList<>();
    }

    /**
     * Used to Listen incoming messages from the network
     */
    public void listen() {
        while(true) {
            try {
                InputMessage message = inboundQueue.take();
                if (message.getCommand().equals("POISON")) break;
                new Thread(() -> this.acceptMessage(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in LobbyController listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }
        }
    }

    /**
     * handles the InputMessage correctly
     * @param message the InputMessage to be handled
     */
    public void acceptMessage(InputMessage message) {}
    //VA MESSO NELLA SPECIFICA LOBBY, tramite utilizzo

    //createNewLobby
    //crea ed aggiunge la Lobby tra quelle disponibili


    //acceptMessage
    //nota: l'eventuale join bisogna che controlli che la lobby esista ancora. Magari l'ultimo player ha quittato
    //ed è stata eliminata la lobby, e quello dopo ha già mandato il comando di join, che va rifiutato.

    //startGame?
    //più corretto fare un getReady. Segna come true (ready) il giocatore nella Lobby (magari la lista di Player si può
    // fare come mappa con booleani collegati ad ogni player), e poi conta il numero di true nella mappa, lo confronta
    // con il numero di giocatori nella lobby, se è < allora non si fa nulla (si attende che gli altri mettano pronto)
    //o, MEGLIO, si restituisce un messaggio tipo "2/3 pronti". Se è == allora si controlla che sia > 1 (per evitare che
    //un giocatore da solo faccia partire la partita). In caso sia un solo giocatore, gli si restituisce "Attendi che si
    //uniscano altri giocatori". Se invece tutto va bene, gli si restituisce "3/3 giocatori pronti. Creazione partita
    // in corso", e si crea il GameController, e poi lo si va a inserire tra i controller del server

    //becameUnready (fa diventare "non pronto" un giocatore specifico)
}
