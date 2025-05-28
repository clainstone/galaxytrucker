package it.polimi.ingsw.utils;

/**
 * Enumeration of event types used for logging game events.
 * These events represent various game state transitions and player actions
 * that need to be logged during gameplay.
 */
public enum EventType {
    RECEIVING_TURN,
    DECIDED_TO_LAND,
    DECIDED_NOT_TO_LAND,
    RECEIVING_CREDITS,
    LOSING_FLIGHT_DAYS,
    END_PROCESSING_OF_A_CARD,
    CARD_EXTRACTION,
    SELECT_ROCKET_COLOR,
    SAYED_START
}
