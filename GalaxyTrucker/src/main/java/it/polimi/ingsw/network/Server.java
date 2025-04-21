package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.network.networkrmi.ServerRMI;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

public class Server implements VirtualServer {
    private VirtualSpecificServer serverRMI;
    //MANCA IL FIELD SERVERSOCKET (ANDRA' MESSO QUANDO IMPLEMENTIAMO LA TECNOLOGIA SOCKET). IDEM VANNO SISTEMATI I VARI METODI QUA SOTTO PER FAR SI' CHE LA SOCKET SIA INTEGRATA CORRETTAMENTE
    private LobbyController lobbyController;
    private final LinkedBlockingQueue<Message> outboundQueue;

    //mappa con <String (nickname giocatore), Boolean (isInGame), GameController (inizialmente null, poi viene fissato dal LobbyController)>
    //per fare una mappa a 3 valori occorre creare una mappa a 2 valori, e il secondo farlo come una Entry con dentro gli altri 2 valori.
    private HashMap<String, Map.Entry<Boolean, GameController>> playersToControllers;

    /**
     * Class constructor.
     */
    public Server() {
        lobbyController = new LobbyController(this);
        outboundQueue = lobbyController.getOutboundQueue();
        serverRMI = new ServerRMI(this);
        //ANDRA' ISTANZIATO IL SERVERSOCKET
        playersToControllers = new HashMap<>();
    }

    /**
     * Listens to incoming messages from the network.
     */
    public void listen() {
        while(true) {
            try {
                Message message = outboundQueue.take();
                //if (message.getCommand().equals("POISON")) break;
                //LA RIGA QUA SOPRA (COPIATA DA GAMECONTROLLER, CHE CONTROLLAVA I COMANDI IN INPUT PER CAPIRE SE FERMARSI A LEGGERE) VA RIFATTA
                //NON SO BENE COME (IMMAGINO FACENDO getType(), MA ANDREBBE DECISA UNA CONVENZIONE ANCHE QUA PER FAR MORIRE IL THREAD DAEMON

                new Thread(() -> acceptMessageOutput(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in Server listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }
        }
    }
    //forse lo si può mettere privato, e lanciarlo alla fine del costruttore (tramite un nuovo thread).

    //listen() metodo che ascolta di continuo su OutBoundQueue e invia i messaggi ai client
    //con controllo su quale SERVER specifico andare ad eseguire.
    //ogni partita ha il suo thread in ascolto
    //pure LobbyController ha il suo thread in ascolto
    //si può fare che Server comunica con ServerSocket e ServerRMI allo stesso identico modo, tramite una interfaccia.
    //Per ognuno di loro ha solo bisogno del metodo acceptMessageOutput e lookForPlayer

    public void acceptMessageOutput(Message message) {
        VirtualSpecificServer correctServer = lookForPlayerInServers(//VA APERTO IL MESSAGEBEAN PER CERCARE IL DESTINATARIO);
        //POI, CHIAMA IL GIUSTO ACCEPTMESSAGEOUTPUT() (METODO DI VIRTUALSPECIFICSERVER).
        // NON SO SE SI POSSA CHIAMARE DIRETTAMENTE ACCEPTMESSAGEOUTPUT() O SE SI DEBBA/POSSA LANCIARE UN NUOVO THREAD CHE ESEGUE QUESTO METODO
    }

    private VirtualSpecificServer lookForPlayerInServers(String playerNickname) {
        //CERCA PRIMA IN SERVER RMI

        //ANDRA' IMPLEMENTATA LA RICERCA NEL SERVERSOCKET

        //SE NON LO TROVA IN NESSUNO DEI DUE LANCIAMO ERRORE DI DEBUG
    }

    //METODO LOOKFORPLAYERINSERVERS
    //VIENE CHIAMATO TRAMITE NUOVO THREAD NEL listen() E VA A CERCARE IL GIOCATORE NEL CORRETTO SERVER (RMI O SOCKET)

    //acceptMessageInput() metodo che prende un messaggio in input dal client e lo infila nella giusta InboundQueue (presa dalla
    //mappa tramite nickname o in quella del LobbyController)

    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)
}
