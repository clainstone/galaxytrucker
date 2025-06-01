package it.polimi.ingsw.utils;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

/**
 * Represents an event that occurs during gameplay.
 * Events store information about what happened, which player was involved, and when it occurred.
 */
public class Event implements Serializable, Comparable<Event> {
    private final String player;
    private final String text;
    private final LocalTime timeStamp;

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

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        timeStamp = LocalDateTime.now().toLocalTime();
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
    public LocalTime getTimeStamp(){
        return timeStamp.truncatedTo(ChronoUnit.SECONDS);
    }
}
