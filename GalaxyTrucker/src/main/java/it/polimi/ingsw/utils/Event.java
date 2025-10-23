package it.polimi.ingsw.utils;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents an event that occurs during gameplay.
 * Events store information about what happened, which player was involved, and when it occurred.
 */
public class Event implements Serializable, Comparable<Event> {
    private static final AtomicInteger sequenceCounter = new AtomicInteger(0);
    private final String player;
    private final String text;
    private final LocalTime timeStamp;
    private final int sequenceNumber;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Creates a new Event with the specified player and descriptive text.
     * The timestamp is automatically set to the current time.
     *
     * @param player The player involved in this event
     * @param text   A description of what occurred
     */
    public Event(String player, String text) {
        this.text = text;
        this.player = player;
        timeStamp = LocalDateTime.now().toLocalTime();
        sequenceNumber = sequenceCounter.incrementAndGet();
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gets the player involved in this event.
     *
     * @return The player's nickname
     */
    public String getPlayer() {
        return player;
    }

    /**
     * Gets the text description of this event.
     *
     * @return The event description
     */
    public String getText() {
        return text;
    }

    /**
     * Gets the timestamp when this event occurred.
     *
     * @return The event timestamp
     */
    public LocalTime getTimeStamp() {
        return timeStamp.truncatedTo(ChronoUnit.SECONDS);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Compares the current Event instance with another Event instance based on their timestamp
     * and, if the timestamps are identical, their sequence number.
     *
     * @param other the Event instance to compare with
     * @return a negative integer, zero, or a positive integer as this Event is less than,
     * equal to, or greater than the specified Event
     */
    @Override
    public int compareTo(Event other) {
        int timeComparison = timeStamp.compareTo(other.timeStamp);
        if (timeComparison != 0) {
            return timeComparison;
        }
        return Long.compare(sequenceNumber, other.sequenceNumber);
    }
}
