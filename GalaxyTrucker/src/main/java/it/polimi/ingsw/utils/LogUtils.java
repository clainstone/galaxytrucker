package it.polimi.ingsw.utils;

import java.util.HashMap;
/**
 * Utility class for formatting log messages based on predefined event types.
 * Contains static methods and templates for consistent message formatting across the application.
 */
public class LogUtils {
    /**
     * Map containing message templates for different event types.
     * Each template is associated with a specific {@link EventType} and can contain
     * format specifiers for dynamic content.
     */
    private static HashMap<EventType, String> FORMATTED_TEMPLATES;

    /**
     * Static initializer block that populates the template map with predefined formats
     * for various event types.
     */
    static{
        FORMATTED_TEMPLATES.put(EventType.RECEIVING_TURN, "received the turn");
        FORMATTED_TEMPLATES.put(EventType.DECIDED_TO_LAND, "decide to land on %s");
        FORMATTED_TEMPLATES.put(EventType.DECIDED_NOT_TO_LAND, "decide not to land on %s");
        FORMATTED_TEMPLATES.put(EventType.RECEIVING_CREDITS, "received %d credits");
        FORMATTED_TEMPLATES.put(EventType.LOSING_FLIGHT_DAYS, "lost %d flight days");
        FORMATTED_TEMPLATES.put(EventType.END_PROCESSING_OF_A_CARD, "%s card ended to be processed");
        FORMATTED_TEMPLATES.put(EventType.CARD_EXTRACTION, "extracted %s card");
        FORMATTED_TEMPLATES.put(EventType.SELECT_ROCKET_COLOR, "selected %s rocket color");
        FORMATTED_TEMPLATES.put(EventType.SAYED_START, "sayed start, the game has started");
    }

    /**
     * Formats a message based on the event type and provided arguments.
     *
     * @param eventType The type of event for which to generate the message
     * @param args Variable arguments to be inserted into the message template
     * @return A formatted string message
     * @throws RuntimeException if the event type is not defined in the templates
     */
    public static String get(EventType eventType, Object... args ){
        String template = FORMATTED_TEMPLATES.get(eventType);
        if(template!=null){
            return String.format(template, args);
        }
        else throw new RuntimeException("Message type not defined");
    }


}
