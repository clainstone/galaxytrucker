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
    private static final HashMap<EventType, String> FORMATTED_TEMPLATES = new HashMap<>();

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Retrieves a formatted message corresponding to the specified event type by replacing
     * placeholders in the template with the provided arguments.
     *
     * @param eventType the type of event for which the message template is retrieved
     * @param args      the values to replace placeholders in the retrieved template
     * @return the formatted message string based on the specified event type and arguments
     */
    public static String get(EventType eventType, Object... args) {
        try {
            String template = FORMATTED_TEMPLATES.get(eventType);
            if (template != null) {
                return String.format(template, args);
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Static initializer block that populates the template map with predefined formats
     * for various event types.
     */
    static {
        //-----Player specific templates-----

        FORMATTED_TEMPLATES.put(EventType.GENERIC, "%s");
        FORMATTED_TEMPLATES.put(EventType.RECEIVING_TURN_TO, "received the turn to %s");
        FORMATTED_TEMPLATES.put(EventType.DECIDED_TO_LAND, "decided to land on %s");
        FORMATTED_TEMPLATES.put(EventType.DECIDED_NOT_TO_LAND, "decided not to land on %s");
        FORMATTED_TEMPLATES.put(EventType.RECEIVING_CREDITS, "received %d credits");
        FORMATTED_TEMPLATES.put(EventType.LOSING_FLIGHT_DAYS, "lost %d flight days");
        FORMATTED_TEMPLATES.put(EventType.SELECT_ROCKET_COLOR, "selected %s rocket color");
        FORMATTED_TEMPLATES.put(EventType.SAID_START, "said start, the game has started");
        FORMATTED_TEMPLATES.put(EventType.DISCONNECTED_BUILDING, "lost all his components because disconnected while building the ship");
        FORMATTED_TEMPLATES.put(EventType.SET_TILE, "set a tile in %d %d position");
        FORMATTED_TEMPLATES.put(EventType.BOOK_COMPONENT, "booked a component");
        FORMATTED_TEMPLATES.put(EventType.LEAVE_COMPONENT, "put back a component in the heap of uncovered tiles");
        FORMATTED_TEMPLATES.put(EventType.DISCARD_DECK, "left the %s deck");
        FORMATTED_TEMPLATES.put(EventType.DRAW_COVERED_CARD, "drew a covered tile: %s");
        FORMATTED_TEMPLATES.put(EventType.DRAW_UNCOVERED_CARD, "drew an uncovered tile: %s");
        FORMATTED_TEMPLATES.put(EventType.PEEK_PILE, "peeked the %s pile of cards");
        FORMATTED_TEMPLATES.put(EventType.REMOVE_COMPONENT, "removed a component from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.ROTATE_COMPONENT, "rotated a component at %d %d position by %d degrees");
        FORMATTED_TEMPLATES.put(EventType.PLACE_ROCKET, "placed the rocket in the %sº position");
        FORMATTED_TEMPLATES.put(EventType.ADD_HUMAN, "added a human at %d %d position");
        FORMATTED_TEMPLATES.put(EventType.ADD_ALIEN, "added an alien of %s color at %d %d position");
        FORMATTED_TEMPLATES.put(EventType.STOP, "decided to stop %s");
        FORMATTED_TEMPLATES.put(EventType.TIMER_START, "started a new timer at position %d");
        FORMATTED_TEMPLATES.put(EventType.DISCONNECTION, "disconnected from the game");
        FORMATTED_TEMPLATES.put(EventType.RECONNECTION, "reconnected to the game");
        FORMATTED_TEMPLATES.put(EventType.ACTIVATE_CANNON, "activated a double cannon at position %d %d using a battery from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.MISSED_SHOT, "has been missed by a %s coming from coordinate %d and %s direction");
        FORMATTED_TEMPLATES.put(EventType.DESTROYED_COMPONENT, "got his component at %d %d position destroyed by a %s coming from %s direction");
        FORMATTED_TEMPLATES.put(EventType.LANDED_ON_PLANET, "landed on the %dº planet");
        FORMATTED_TEMPLATES.put(EventType.MOVED_GOOD, "moved a %s good to %d %d position");
        FORMATTED_TEMPLATES.put(EventType.REMOVED_GOOD, "removed a %s good from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.ACTIVATE_ENGINE, "activated a double engine at %d %d position using a battery from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.ACTIVATE_SHIELD, "activated a shield at %d %d position using a battery from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.EXPOSED_CONNECTORS_CALCULATION, "calculated %d exposed connectors");
        FORMATTED_TEMPLATES.put(EventType.REMOVE_BATTERY, "removed a battery from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.REMOVE_CREW_MEMBER, "removed a crew member from %d %d position");
        FORMATTED_TEMPLATES.put(EventType.ROLL_DICE, "rolled two dices, their sum is %d");
        FORMATTED_TEMPLATES.put(EventType.CARD_EXTRACTION, "extracted %s card");
        FORMATTED_TEMPLATES.put(EventType.EARLY_LANDING, "will land as soon as the next card is drawn");


        //-----Game generic templates-----
        FORMATTED_TEMPLATES.put(EventType.END_PROCESSING_OF_A_CARD, "%s card finished being processed");
        FORMATTED_TEMPLATES.put(EventType.PHASE_START, "%s has started");
        FORMATTED_TEMPLATES.put(EventType.PHASE_END, "%s has ended");
        FORMATTED_TEMPLATES.put(EventType.TIMER_ELAPSED, "The timer elapsed, but it was not on the last slot");
        FORMATTED_TEMPLATES.put(EventType.TIMER_ELAPSED_LAST_SLOT, "The timer elapsed, and it wasn't on the last slot");
        FORMATTED_TEMPLATES.put(EventType.TIMER_START_SYSTEM, "The timer has started");
        FORMATTED_TEMPLATES.put(EventType.DEFEATED, "lands early; now is a spectator");


        //-----Cards specific templates-----
        FORMATTED_TEMPLATES.put(EventType.CURRENT_CRITERION_COMBAT_ZONE, "The current criterion of Combat Zone card is %s");
        FORMATTED_TEMPLATES.put(EventType.CURRENT_PENALTY_COMBAT_ZONE, "The current penalty of Combat Zone card is %s");
        FORMATTED_TEMPLATES.put(EventType.PLAYER_CRITERION_WINNER, "was the player with less %s");
        FORMATTED_TEMPLATES.put(EventType.NOT_ENOUGH_ITEM, "doesn't have enough %s");
        FORMATTED_TEMPLATES.put(EventType.CURRENT_SHOT, "The current shot is %s with index %d");
        FORMATTED_TEMPLATES.put(EventType.BEEN_HIT, "has been hit at %d %d coordinates");
        FORMATTED_TEMPLATES.put(EventType.BEEN_MISSED, "has been missed by a %s");
        FORMATTED_TEMPLATES.put(EventType.NO_CONNECTED_CABINS, "doesn't have any cabin connected to another one in his ship");
        FORMATTED_TEMPLATES.put(EventType.CURRENT_METEOR, "The current meteor is %s with index %d");
        FORMATTED_TEMPLATES.put(EventType.SURVIVED_TO_SHOT, "survived a shot, %s");
        FORMATTED_TEMPLATES.put(EventType.DECLARED_ENGINE_POWER, "declared %d engine power");
        FORMATTED_TEMPLATES.put(EventType.ZERO_ENGINE_POWER_LOSE, "is going to lose because they have declared 0 engine power");
        FORMATTED_TEMPLATES.put(EventType.WON_AGAINST_ENEMY, "won against %s enemy, who will no longer be able to attack eventual further players");
        FORMATTED_TEMPLATES.put(EventType.DREW_AGAINST_ENEMY, "drew against %s enemy, who will be able to attack eventual further players");
        FORMATTED_TEMPLATES.put(EventType.LOST_AGAINST_ENEMY, "lost against %s enemy, who will be able to attack eventual further players");
        FORMATTED_TEMPLATES.put(EventType.DECLARED_FIRE_POWER, "declared %f1.f fire power");
        FORMATTED_TEMPLATES.put(EventType.BEING_ATTACKED, "is being attacked by the enemy");
        FORMATTED_TEMPLATES.put(EventType.GAINED_FLIGHT_DAYS, "gained %d flight days");


        //-----Lobby specific templates-----
        FORMATTED_TEMPLATES.put(EventType.JOINED_LOBBY, "registered to this lobby %s");
        FORMATTED_TEMPLATES.put(EventType.DECIDED_GAME, "decided to play a %s with %d players");
        FORMATTED_TEMPLATES.put(EventType.DISCONNECTED_LOBBY, "disconnected from this lobby");

        //-----Server specific templates-----
        FORMATTED_TEMPLATES.put(EventType.SERVER_ERROR, "Error when connecting to the server, try again");
        FORMATTED_TEMPLATES.put(EventType.SERVER_OFFLINE, "Server is offline, try again");
    }


}
