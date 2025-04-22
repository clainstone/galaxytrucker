package it.polimi.ingsw.controller;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.lobby.Lobby;
import it.polimi.ingsw.lobby.LobbyExecutor;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.network.VirtualServer;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Controller that manages the logic behind the Lobbies.
 * @author Daniele Panza
 */
public class LobbyController implements Controller {
    private final LinkedBlockingQueue<Message> outboundQueue;
    private final LinkedBlockingQueue<InputMessage> inboundQueue;
    private VirtualServer server;

    //Mappa con i nickname (String) e le corrispettive lobbies (Lobby)
    private HashMap<String, Lobby> playerToLobby;
    private LinkedList<Lobby> activeLobbies;
    private LobbyExecutor lobbyExecutor;

    /**
     * Class constructor.
     * @param server the Server that this LobbyController uses to communicates with the clients
     */
    public LobbyController(VirtualServer server) {
        this.server = server;
        outboundQueue = new LinkedBlockingQueue<>();
        inboundQueue = new LinkedBlockingQueue<>();
        playerToLobby = new HashMap<>();
        activeLobbies = new LinkedList<>();
        lobbyExecutor = new LobbyExecutor(this);
        new Thread(() -> server.listen(outboundQueue)).start();
        //VA FATTO PARTIRE UN THREAD DI SERVER CHE ESEGUE LISTEN SU THIS.OUTBOUNDUQUE
    }

    /**
     * Listens to incoming messages from the network.
     */
    public void listen() {
        while(true) {
            try {
                InputMessage message = inboundQueue.take();
                if (message.getCommand().equals("POISON")) break;
                new Thread(() -> lobbyExecutor.acceptMessage(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in LobbyController listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }
        }
    }
    //forse lo si può mettere privato, e lanciarlo alla fine del costruttore (tramite un nuovo thread).
    //stessa cosa in GameController

    /**
     * Sends the message to the network module, in order to forward it to the correct Clients.
     * @param message the message to be sent
     */
    public void sendMessage(Message message) {
        synchronized (outboundQueue) {
            try {
                System.out.println("Tutto ha funzionato"); //debug
                outboundQueue.offer(message, 1, TimeUnit.DAYS);
            } catch (InterruptedException e) {
                System.out.println("ERRORE : sendMessage interruptedexception");
            }
        }
    }

    /**
     * Sets up a new player in the correct Lobby.
     * Either puts the player in an existing Lobby that is not yet full, or creates a new one.
     * @param message the input message, containing the setup command, sent by the new player
     */
    public synchronized void setup(InputMessage message) {
        String playerNickname = message.getSender();
        if(!playerToLobby.containsKey(playerNickname)) {
            Lobby lobby = getFirstLobby();
            if(lobby != null) {
                joinLobby(playerNickname, lobby);
            } else {
                //create new lobby
            }
        } else {
            throw new AlreadyPresentException("The player has already done the setup"); //messaggio "di debug". Avviene solo in casi di bug estremo (il comando setup non è passato al ClientController tra i comandi nella mappa dei comandi)
        }
    }

    /**
     * Looks for the first Lobby that is open in the List of Lobbies.
     * If there are no open Lobbies, it returns null.
     * @return the first open Lobby, or null in case there are none
     */
    private Lobby getFirstLobby() {
        if(activeLobbies.isEmpty()) {
            return null;
        } else {
            for (Lobby lobby : activeLobbies) {
                if(lobby.isOpen()) {
                    return lobby;
                }
            }
            return null;
        }
    }
    //non so se sia corretto mettere anche questo metodo synchronized. Viene chiamato solo da setup, quindi dovrebbe
    //essere già chiamato da un solo thread per volta. Inoltre, non so se darebbe problemi (perché venendo chiamato da
    //dentro setup, il lock su this lo avrebbe già preso il metodo setup). Non so se setup, durante la chiamata di
    //getFirstLobby, lasci il lock. Non dovrebbe lasciarlo (anche perché poi si rischia che un altro thread provi a fare
    //setup)

    /**
     * Inserts a specific player in a specific Lobby.
     * @param playerNickname the player that is joining the Lobby
     * @param lobby the Lobby to be joined by the player
     */
    private void joinLobby(String playerNickname, Lobby lobby) {
        lobby.join(playerNickname);

        if(lobby.isFull()) {
            //POTREI CHIAMARE UN METODO "STARTGAME" IN CUI FARE I PASSAGGI QUA ELENCATI:
            //FAI getPlayers() DALLA LOBBY
            //CREA GAMECONTROLLER (BISOGNA CREARE LE OUTBOUND E INBOUND QUEUE DIRETTAMENTE QUANDO SI ISTANZIA GAMECONTROLLER) (BISOGNA CREARE LO STARTMESSAGE A PARTIRE DALLA LISTA DI NICKNAME OTTENUTA TRAMITE getPlayers())
            //INSERISCI GAMECONTROLLER NEL SERVER (SI PASSA SIA IL GAMECONTROLLER CHE LA LISTA DI NICKNAME DEI GIOCATORI A CUI ASSOCIARE QUESTO GAMECONTROLLER NELLA MAPPA)
            //DISTRUGGI LA LOBBY UNA VOLTA FINITO (RIMUOVENDOLA DALLA LISTA DI LOBBY ATTIVE, E DALLA MAPPA playerToLobby (SI SFRUTTA LA LISTA DI NICKNAME OTTENUTA TRAMITE getPlayers())
        }
    }

    //CREATE NEW LOBBY (METODO)
    //crea ed aggiunge la Lobby tra quelle disponibili

    public void getStatus(InputMessage message) {
        //DA IMPLEMENTARE
        //CHIAMA IL METODO GETSTATUS() SULLA LOBBY CORRETTA, SOLO SE IL PLAYER E' GIA' IN UNA LOBBY
        //(IL PLAYER DOVREBBE ESSERE GIA' IN UNA LOBBY, VISTO CHE VIENE INSERITO DI DEFAULT QUANDO IL CLIENTCONTROLLER SI CONNETTE AL SERVER)
        //DEVO CAPIRE SE E' POSSIBILE FARE UN LOCK "di gruppo", PERCHE' SI POSSONO AVERE MOLTI THREAD CHE ESEGUONO GETSTATUS IN CONTEMPORANEA,
        //MA NESSUN THREAD CHE ESEGUE SETUP NELLO STESSO MOMENTO (IN REALTA' CHE ESEGUE JOIN, MA DIREI CHE SE SI RIESCE A LIMITARE L'INTERO COMANDO SETUP VA BENE UGUALE)
        //NON SONO RIUSCITO, PER ORA, A TROVARE UNA SOLUZIONE (CHE PERO' CREDO ESISTA)
    }

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public LinkedBlockingQueue<InputMessage> getInboundQueue() {
        return inboundQueue;
    }

}
