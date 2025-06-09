package it.polimi.ingsw.client.gui.request;

import java.util.HashMap;

public class RequestsRegistry {

    private static RequestsRegistry instance;

    private HashMap<Integer, Request> requests;

    private RequestsRegistry() {
        requests = new HashMap<>();
    }

    public static RequestsRegistry getInstance() {
        if(instance == null)
            instance = new RequestsRegistry();
        return instance;
    }

    public synchronized void addRequest(Request request) {
        requests.put(request.getMessageID(), request);
    }

    public synchronized Request getRequest(Integer messageID) {
        return requests.get(messageID);
    }

    public synchronized void removeRequest(Integer messageID) {
        requests.remove(messageID);
    }
}
