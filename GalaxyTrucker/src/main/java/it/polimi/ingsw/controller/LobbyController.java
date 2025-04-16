package it.polimi.ingsw.controller;

import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.network.VirtualServer;

import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;

public class LobbyController implements Controller {
    //private final LinkedBlockingQueue<Message> outboundQueue;
    //private final LinkedBlockingQueue<Message> inboundQueue;
    private VirtualServer server;
    private HashMap<Integer, Lobby> activeLobbies;


    //costruttore

    //createNewLobby
    //crea ed aggiunge la Lobby tra quelle disponibili

    //listen() che chiama acceptMessage

    //acceptMessage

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
