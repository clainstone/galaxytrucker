package it.polimi.ingsw.view.events;


import java.io.Serializable;
import java.time.LocalDateTime;
/**
 * Represents an event that occurs during gameplay.
 * Events store information about what happened, which player was involved, and when it occurred.
 */
public class Event implements Serializable, Comparable<Event> {
    private final String player;
    private final String text;
    private final LocalDateTime timeStamp;

    /**
     * Creates a new Event with the specified player and descriptive text.
     * The timestamp is automatically set to the current time.
     *
     * @param player The player involved in this event
     * @param text A description of what occurred
     */
    public Event(String player, String text) {
        this.text = text;
        this.player = player;
        timeStamp = LocalDateTime.now();
    }

    /**
     * Compares this event to another event based on their timestamp.
     * @param other the object to be compared.
     * @return a negative integer, zero, or a positive integer as this event is less than, equal to, or greater than the specified event.
     */
    public int compareTo(Event other){
        return timeStamp.compareTo(other.timeStamp);
    }

    /**
     * Gets the player involved in this event.
     *
     * @return The player's nickname
     */
    public String getPlayer(){
        return player;
    }

    /**
     * Gets the text description of this event.
     *
     * @return The event description
     */
    public String getText(){
        return text;
    }

    /**
     * Gets the timestamp when this event occurred.
     *
     * @return The event timestamp
     */
    public LocalDateTime getTimeStamp(){
        return timeStamp;
    }
}
