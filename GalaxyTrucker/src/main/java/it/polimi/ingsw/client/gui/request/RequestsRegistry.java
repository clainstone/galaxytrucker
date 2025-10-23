package it.polimi.ingsw.client.gui.request;

import java.util.HashMap;

/**
 * RequestsRegistry is a singleton class responsible for managing a registry of {@code Request} objects.
 * It allows adding, retrieving, and removing requests based on a unique message ID.
 */
public class RequestsRegistry {

    private static RequestsRegistry instance;

    private HashMap<Integer, Request> requests;

/*================================CONSTRUCTORS AREA==================================*/
    private RequestsRegistry() {
        requests = new HashMap<>();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public synchronized void addRequest(Request request) {
        requests.put(request.getMessageID(), request);
    }

    public synchronized Request getRequest(Integer messageID) {
        return requests.get(messageID);
    }

    public synchronized void removeRequest(Integer messageID) {
        requests.remove(messageID);
    }

/*================================GETTERS AREA==================================*/
    public static RequestsRegistry getInstance() {
        if (instance == null)
            instance = new RequestsRegistry();
        return instance;
    }
}
