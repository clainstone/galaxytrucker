package it.polimi.ingsw.utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.stream.Collectors;

/**
 * An event registry that manages and stores game events in both ascending and descending order.
 * Events can be filtered by player and retrieved with various constraints.
 * The registry maintains two linked lists for different access patterns:
 * - eventListAsc: Events in chronological order (oldest to newest)
 * - eventListDesc: Events in reverse chronological order (newest to oldest)
 */
public class EventRegistry implements Serializable, Cloneable {
    private LinkedList<Event> eventListAsc;
    private LinkedList<Event> eventListDesc;

/*================================CONSTRUCTORS AREA==================================*/
    public EventRegistry() {
        eventListAsc = new LinkedList<>();
        eventListDesc = new LinkedList<>();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Adds a new event to the registry.
     *
     * @param event The event to be added
     */
    public synchronized void addEvent(Event event) {
        eventListAsc.add(event);
        eventListDesc.push(event);
    }

    /**
     * Retrieves all events in chronological order that belong to a specific player.
     *
     * @param nickname The nickname of the player whose events should be retrieved, or null if only generic events
     *                 should be retrieved, e.g. "Game started" or "Game ended" events, or "Player joined" events,
     * @return An ArrayList containing all events in chronological order that belong to the specified player or a list
     * of generic events if the nickname is null.
     */
    public synchronized ArrayList<Event> getEventsByPlayer(String nickname) {
        if (nickname == null)
            return eventListAsc.stream().filter(event -> event.getPlayer() == null).collect(Collectors.toCollection(ArrayList::new));
        else
            return eventListAsc.stream().filter(event -> event.getPlayer().equals(nickname)).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Retrieves the last n events in chronological order.
     *
     * @param limit The maximum number of events to retrieve
     * @return An ArrayList containing the last n events in chronological order
     */
    public synchronized ArrayList<Event> getLastEvents(int limit) {
        return eventListDesc.stream().limit(limit).sorted().collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Retrieves the last n events in chronological order that belong to a specific player.
     *
     * @param nickname The nickname of the player whose events should be retrieved, or null if only generic events
     *                 should be retrieved, e.g. "Game started" or "Game ended" events, or "Player joined" events,
     * @return An ArrayList containing n events in chronological order that belong to the specified player or a list
     * of generic events if the nickname is null.
     */
    public synchronized ArrayList<Event> getLastEventsByPlayer(int limit, String nickname) {
        if (nickname == null)
            return eventListAsc.stream().limit(limit).filter(event -> event.getPlayer() == null).sorted().collect(Collectors.toCollection(ArrayList::new));
        else
            return eventListAsc.stream().limit(limit).filter(event -> event.getPlayer().equals(nickname)).sorted().collect(Collectors.toCollection(ArrayList::new));
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves all events in chronological order.
     *
     * @return An ArrayList containing all events in chronological order
     */
    public synchronized ArrayList<Event> getEvents() {
        return new ArrayList<>(eventListAsc);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    public synchronized EventRegistry clone() {
        try {
            EventRegistry clone = (EventRegistry) super.clone();
            clone.eventListDesc = new LinkedList<>(eventListDesc);
            clone.eventListAsc = new LinkedList<>(eventListAsc);
            return clone;

        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }


}
