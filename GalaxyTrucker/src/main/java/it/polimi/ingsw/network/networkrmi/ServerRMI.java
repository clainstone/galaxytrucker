package it.polimi.ingsw.network.networkrmi;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.network.Server;
import it.polimi.ingsw.network.VirtualSpecificServer;

import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Is the specific server that manages messages coming from and to the Clients that use RMI.
 * @author Daniele Panza
 */
public class ServerRMI implements VirtualServerRMI, VirtualSpecificServer {
    private HashMap<String, VirtualClientControllerRMI> clients;
    private final LinkedBlockingQueue<InputMessage> inboundQueue;
    private Server server;

    /**
     * Class constructor.
     * @param server the Server that this ServerRMI passes the incoming messages to
     */
    public ServerRMI(Server server) {
        clients = new HashMap<>();
        inboundQueue = new LinkedBlockingQueue<>();
        this.server = server;
    }

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public void connect(String playerNickname, VirtualClientControllerRMI client) throws RemoteException, AlreadyPresentException {
        synchronized (this.clients) {
            if(!lookForPlayer(playerNickname)) {
                this.clients.put(playerNickname, client);
            } else {
                throw new AlreadyPresentException("This nickname has already been taken. Choose a new nickname"); //da mostrare al giocatore
            }
        }
    }

    /**
     * Listens to incoming messages from the clients.
     */
    public void listen() {
        while(true) {
            try {
                InputMessage message = inboundQueue.take();
                if (message.getCommand().equals("POISON")) break;
                new Thread(() -> server.acceptMessageInput(message)).start();
                Thread.sleep(1);
            } catch (InterruptedException e) {
                System.out.println("ERROR : InterruptedException has been thrown in ServerRMI listener"); //non deve andare al player é di debug
                e.printStackTrace();
            }
        }
    }
    //forse lo si può mettere privato, e lanciarlo alla fine del costruttore (tramite un nuovo thread).

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public void acceptMessageOutput(Message message) {
        //IMPLEMENTAZIONE DA DECIDERE:
        //SI PUO' O CHIAMARE UN "acceptMessageModel()" di ClientControllerRMI (per tutti e 4 potenziali giocatori a cui è rivolto il messaggio)
        //OPPURE SI PUO' SFRUTTARE RMI PER FARE LE CHIAMATE REMOTE CORRETTE GIA' DA QUA (sempre per i soli giocatori a cui è rivolto il messaggio)
        //IN ENTRAMBI I CASI BISOGNA STARE ATTENTI ALLA SINCRONIZZAZIONE, PER EVITARE CHE LA VIEW POSSA LEGGERE IL SUO MODEL LOCALE MENTRE ESSO STA VENENDO AGGIORNATO
        // E ANCHE PER EVITARE CHE INVII COMANDI MENTRE STANNO ARRIVANDO LE RISPOSTE AI COMANDI PRECEDENTI (questo aveva proposto Alessandro di farlo tramite un contatore dentro il Message)
    }
    //lo avevo pensato inizialmente così:
    //questo metodo guarda il messaggio che "si vuole inviare" e chiama i giusti metodi remoti tramite RMI su ClientControllerRMI

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public boolean lookForPlayer(String playerNickname) {
        for (String nickname : clients.keySet()) {
            if (nickname.equals(playerNickname)) {
                return true;
            }
        }
        return false;
    }

    //in teoria eredita il javadoc dall'interfaccia
    @Override
    public LinkedBlockingQueue<InputMessage> getInboundQueue() {
        return inboundQueue;
    }
}
