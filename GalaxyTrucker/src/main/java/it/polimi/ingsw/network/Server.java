package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.network.networkrmi.ServerRMI;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.NoSuchElementException;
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
     * Listens to incoming messages from the Model, and passes them to the correct VirtualSpecificServer.
     * In order to choose which VirtualSpecificServer to pass the messages to, it looks for the receiver in the VirtualSpecificServers.
     */
    public void listen() {
        while(true) {
            try {
                Message message = outboundQueue.take();
                //if (message.getCommand().equals("POISON")) break;
                //LA RIGA QUA SOPRA (COPIATA DA GAMECONTROLLER, CHE CONTROLLAVA I COMANDI IN INPUT PER CAPIRE SE FERMARSI A LEGGERE) VA RIFATTA
                //NON SO BENE COME (IMMAGINO FACENDO getType(), MA ANDREBBE DECISA UNA CONVENZIONE ANCHE QUA PER FAR MORIRE IL THREAD DAEMON)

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
        if(message.getType() == "MESSAGE_WRAPPER") {
            MessageWrapper wrapper = (MessageWrapper) message;

        }
        VirtualSpecificServer correctServer = lookForPlayerInServers(//wrapper.getJsonMessage().deserialize().getPromptReceivers().get(0)); //NON SO COME FARE DESERIALIZE(), inoltre non so se la chiamata che passa per getJsonMessage vada a modificare la stringa, e quindi vada poi re-serializzata
        correctServer.acceptMessageOutput(message); // NON SO SE SI POSSA CHIAMARE DIRETTAMENTE ACCEPTMESSAGEOUTPUT() O SE SI DEBBA/POSSA LANCIARE UN NUOVO THREAD CHE ESEGUE QUESTO METODO
    }

    private VirtualSpecificServer lookForPlayerInServers(String playerNickname) {
        if(serverRMI.lookForPlayer(playerNickname)) {
            return serverRMI;
            //ANDRA' IMPLEMENTATA LA RICERCA NEL SERVERSOCKET
        } else {
            throw new NoSuchElementException("Player " + playerNickname + " not found in any server");
        }
    }

    public void acceptMessageInput(InputMessage message) {
        //SE E' IL PRIMO MESSAGGIO CHE SI RICEVE DAL PLAYER, CREARE UNA NUOVA ENTRY NELLA MAPPA playersToControllers
        //PER FARLO SI FA playersToControllers.put(nickname, new SimpleEntry(false, null)
    }
    //acceptMessageInput() metodo che prende un messaggio in input dal client e lo infila nella giusta InboundQueue (presa dalla
    //mappa tramite nickname o in quella del LobbyController)

    public void addGameController(GameController gameController, LinkedList<String>) {
        //SI AGGIORNA LA MAPPA playersToControllers ANDANDO A SCORRERE PER OGNI NICKNAME DI GIOCATORE (NELLA LISTA PRESA IN INPUT DA QUESTO METODO) E CAMBIANDO DA false A true il Boolean, E DA null A gameController (passato in input)
    }
    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)
    //associa anche i giocatori che erano nella Lobby a questo nuovo GameController
}
