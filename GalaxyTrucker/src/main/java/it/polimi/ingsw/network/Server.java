package it.polimi.ingsw.network;

import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.network.networkrmi.ServerRMI;

import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Is the main server that manages messages coming from and to the Clients.
 * It actually does not implement any kind of network code (as in RMI or Socket), but instead creates two specific servers, from which it receives the inputs, and to which it sends the outputs.
 * @author Daniele Panza
 */

public class Server implements VirtualServer {
    private final VirtualSpecificServer serverRMI;
    //MANCA IL FIELD SERVERSOCKET (ANDRA' MESSO QUANDO IMPLEMENTIAMO LA TECNOLOGIA SOCKET). IDEM VANNO SISTEMATI I VARI METODI QUA SOTTO PER FAR SI' CHE LA SOCKET SIA INTEGRATA CORRETTAMENTE
    private final Controller lobbyController;

    //mappa con <String (nickname giocatore), Boolean (isInGame), Controller (inizialmente null, poi viene fissato dal LobbyController. Rappresenta il GameController)>
    //per fare una mappa a 3 valori occorre creare una mappa a 2 valori, e il secondo farlo come una Entry con dentro gli altri 2 valori.
    private HashMap<String, Map.Entry<Boolean, Controller>> playersToControllers;

    /**
     * Class constructor.
     */

    public Server() {
        lobbyController = new LobbyController(this);
        serverRMI = new ServerRMI(this);
        //ANDRA' ISTANZIATO IL SERVERSOCKET
        playersToControllers = new HashMap<>();
    }

    /**
     * Listens to incoming messages from the Model.
     * @param outboundQueue the LinkedBlockingQueue of Messages that this method listens from
     */

    @Override
    public void listen(LinkedBlockingQueue<Message> outboundQueue) {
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
    //listen() metodo che ascolta di continuo su OutBoundQueue e invia i messaggi ai client
    //con controllo su quale SERVER specifico andare ad eseguire.
    //ogni partita ha il suo thread in ascolto
    //pure LobbyController ha il suo thread in ascolto
    //si può fare che Server comunica con ServerSocket e ServerRMI allo stesso identico modo, tramite una interfaccia.
    //Per ognuno di loro ha solo bisogno del metodo acceptMessageOutput e lookForPlayer

    /**
     * Sends the message to the correct VirtualSpecificServer.
     * In order to choose which VirtualSpecificServer to pass the messages to, it looks for the receiver in the VirtualSpecificServers.
     * @param message the message to be sent
     */

    public void acceptMessageOutput(Message message) {
        if(message.getType() == "MESSAGE_WRAPPER") {
            MessageWrapper wrapper = (MessageWrapper) message;
        }
        //VirtualSpecificServer correctServer = lookForPlayerInServers(//wrapper.getJsonMessage().deserialize().getPromptReceivers().get(0)); //NON SO COME FARE DESERIALIZE(), inoltre non so se la chiamata che passa per getJsonMessage vada a modificare la stringa, e quindi vada poi re-serializzata
        //correctServer.acceptMessageOutput(message); // NON SO SE SI POSSA CHIAMARE DIRETTAMENTE ACCEPTMESSAGEOUTPUT() O SE SI DEBBA/POSSA LANCIARE UN NUOVO THREAD CHE ESEGUE QUESTO METODO
    }

    /**
     * Looks for the player in the VirtualSpecificServers.
     * @param playerNickname the nickname of the player to be looked for
     * @return the VirtualSpecificServer in which the player was found
     */

    private VirtualSpecificServer lookForPlayerInServers(String playerNickname) {
        if(serverRMI.lookForPlayer(playerNickname)) {
            return serverRMI;
            //ANDRA' IMPLEMENTATA LA RICERCA NEL SERVERSOCKET
        } else {
            throw new NoSuchElementException("Player " + playerNickname + " not found in any server");
        }
    }

    /**
     * Sends the InputMessage to the correct Controller.
     * If the player that is sending the InputMessage is in a game, the message is sent to the correct GameController.
     * If he is not in a game, the message is instead sent to the LobbyController.
     * If the message is the first coming from that player, an entry for him is also initialized in the HashMap playersToControllers
     * @param message the message to be sent
     */

    public void acceptMessageInput(InputMessage message) {
        String playerNickname = message.getSender();
        Controller specificGameController;

        synchronized (playersToControllers) {
            if(playersToControllers.containsKey(playerNickname)) {
                if(playersToControllers.get(playerNickname).getKey()) {
                    specificGameController = playersToControllers.get(playerNickname).getValue();
                } else {
                    specificGameController = lobbyController;
                }

                synchronized(specificGameController.getInboundQueue()) { //per ora non serve questo sincronizzato, in quanto questo metodo (acceptMessageInput di Server) mi pare sia l'unico a inserire InputMessage nell'InboundQueue di un qualunque Controller (sia esso LobbyController o GameController)
                    try {
                        specificGameController.getInboundQueue().offer(message, 1, TimeUnit.DAYS);
                    } catch (InterruptedException e) {
                        System.out.println("ERRORE : acceptMessageInput interruptedexception");
                    }
                }
            } else {
                playersToControllers.put(playerNickname, new AbstractMap.SimpleEntry(false, null));
                specificGameController = lobbyController;
                synchronized(specificGameController.getInboundQueue()) { //per ora non serve questo sincronizzato, in quanto questo metodo (acceptMessageInput di Server) mi pare sia l'unico a inserire InputMessage nell'InboundQueue di un qualunque Controller (sia esso LobbyController o GameController)
                    try {
                        specificGameController.getInboundQueue().offer(message, 1, TimeUnit.DAYS);
                    } catch (InterruptedException e) {
                        System.out.println("ERRORE : acceptMessageInput interruptedexception");
                    }
                }
            }
        }
    }
    //acceptMessageInput() metodo che prende un messaggio in input dal client e lo infila nella giusta InboundQueue (presa dalla
    //mappa tramite nickname o in quella del LobbyController)

    /**
     * Registers the GameController inside this class and links the correct players (by their nicknames) to it.
     * @param gameController the GameController to be registered
     * @param playerNicknames the nicknames of the players that need to be linked to the GameController
     */

    @Override
    public void addGameController(GameController gameController, LinkedList<String> playerNicknames) {
        synchronized (playersToControllers) {
            for (String nickname : playerNicknames) {
             //   playersToControllers.get(nickname).setValue(true, gameController); //DA CONTROLLARE SE SETVALUE DI SIMPLEENTRY FUNZIONI COSI' (non credo) (credo setValue vada a settare la terza cella della nostra mappa)
            }
        }
    }
    //addGameController (il LobbyController, quando fa iniziare la partita, crea il GameController e lo inserisce qua)
    //associa anche i giocatori che erano nella Lobby a questo nuovo GameController


    //ogni GameController e LobbyController (è uno solo) ha i suoi Inbound e Outbound Queue. Altrimenti creerebbe problemi. ad es:
    //listen() di un GameController potrebbe rimuovere dalla InboundQueue il messaggio rivolto a un altro GameController.
    //per risolvere, acceptMessage di Server controlla a quale GameController far andare il messaggio (guardando dalla mappa
    //playersToControllers) e lo inserisce nella corretta InBoundQueue. Per quanto riguarda la OutboundQueue,
    //invece, ogni volta che se ne viene a creare una (che sia nel GameController, o nella Lobby) viene fatto partire
    //un thread apposta che esegue listen() di Server su quella OutBoundQueue.
    //va messa una inboundqueue e una outbound queue nel LobbyController, altrimenti come fa ad arrivare lì il comando
    //per la creazione di una nuova Lobby?

    //---------------------------------------------------------------------

    /*QUANDO ARRIVA UN MESSAGGIO DAL GAMECONTROLLER :
    *é necessaria una mappa outboundQueue, GameController(cosí quando arriva un messaggio si estraggono tutti i player a cui inviarlo)
    *
    * 1- si fa la get dell'outboundQueue(ottenendo il gameController)
    * 2- si ottiene la lista dei nickname in quella partita
    * 3- si invia a tutti quei player in messaggio, per ora solo con rmi
    *
    * la playersToController é utile solo quando si invia un messaggio al gameController, al contrario é inefficiente ricercare i players per gameController
    *
    * Trovo molto scomoda tutta quella logica annidata nel lobbyController, conviene fare semplicemente una lobby con tutta la logica all'interno( con la grant di due comandi)
     */


}
