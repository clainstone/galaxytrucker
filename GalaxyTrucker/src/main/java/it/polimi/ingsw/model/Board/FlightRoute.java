package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents the flightRoute, the place where rockets fly.
 *
 * @author alessandro
 */
public class FlightRoute implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(FlightRoute.class);

    /**
     * Represents the first starting position on this level game
     */
    private int firstStartingPos;
    /**
     * Represents the second starting position on this level game
     */
    private int secondStartingPos;
    /**
     * Represents the third starting position on this level game
     */
    private int thirdStartingPos;
    /**
     * Represents the fourth starting position on this level game
     */
    private int fourthStartingPos;
    /**
     * In playerOrdersList indexOf(player1) < indexOf(player2) only if
     * * player1 has an advantage over the player2. Positions of players are changed dynamically by
     * function. Every position in the route is not module maxPos, so it can theoretically go from minus infinite to plus infinite
     */
    private ArrayList<LightPlayer> playersOrderList;
    /**
     * Represents the maximum number of slots of the flight route considering the level
     * of the game
     */
    private int maxPos;

    /**
     * Class constructor, create the flightRoute's starting positions considering the type of the game.
     *
     * @param trialRun is true if this is a trialRun
     */
    public FlightRoute(boolean trialRun) {
        firstStartingPos = 0;
        if (trialRun) {
            secondStartingPos = -2;
            thirdStartingPos = -3;
            fourthStartingPos = -4;
            maxPos = 18;
        } else {
            secondStartingPos = -3;
            thirdStartingPos = -5;
            fourthStartingPos = -6;
            maxPos = 24;
        }
        playersOrderList = new ArrayList<>();
    }

    /**
     * Default constructor used by Jackson
     */
    public FlightRoute() {
    }


    /**
     * Sets the starting position for a player in the flight route. This method ensures that
     * the position chosen is valid and not already occupied by another player. If the position
     * is available, the player is added to the flight route, and the list of players is sorted
     * based on their positions.
     *
     * @param nick           the nickname of the player who is choosing a starting position
     * @param positionChosen the desired starting position for the player (1-based index): 1 means first, 2 means second
     *                       and so on...
     * @throws AlreadyTakenPositionException if the chosen position is already occupied by another player
     */
    public void setStartingPos(String nick, int positionChosen) throws AlreadyTakenPositionException { //é necessario controllare che un giocatore non possa scegliere una posizione giá presa

        // the first player that has finished to build can either choose to be in the last position
        int effectivePositionChosen;
        switch(positionChosen) {
            case 1:
                effectivePositionChosen = firstStartingPos; //if the player has chosen to be the first then he occupies the 0 position in the grid
                break;
            case 2:
                effectivePositionChosen = secondStartingPos;
                break;
            case 3:
                effectivePositionChosen = thirdStartingPos;
                break;
            default:
                effectivePositionChosen = fourthStartingPos;
                break;
        }
        if (!findPositionConflicts(effectivePositionChosen)) {
            playersOrderList.add(new LightPlayer(nick, effectivePositionChosen));
            playersOrderList.sort(new PositionComparator());
        } else throw new AlreadyTakenPositionException("That position on the flight route is busy");
    }

    /**
     * Private method used only in addPlayerPos, see rules about how are steps considered in the game
     *
     * @param player the player whose position I want to get the information about the next free box
     * @param steps  number of forward or backward steps in the FlightRoute
     * @return the index of the next empty box reachable considering other player's position
     */
    private int nextEmptyPosition(LightPlayer player, int steps) {
        int counter = steps; //counter variables represents how many steps are needed to move the player forward according to game's rules
        boolean isSomeonePresent; //this is used in the next for loop to indicate if there is another player in startPos position
        if (steps > 0) {
            int startPos = player.getPlayerPos() + 1;//to start the player is temporary moved forward of one position
            while (counter > 0) {
                isSomeonePresent = false;
                for (int i = 0; i < playersOrderList.size(); i++) {
                    if (i != playersOrderList.indexOf(player)) {
                        if (Math.floorMod(startPos, maxPos) == Math.floorMod((playersOrderList.get(i).getPlayerPos()), maxPos)) {
                            startPos++;
                            isSomeonePresent = true;
                            break;
                        }
                    }
                }
                if (!isSomeonePresent) {
                    startPos++;
                    counter--;
                }
            }
            return startPos - 1;
        } else {
            int startPos = player.getPlayerPos() - 1;
            counter = -counter;
            while (counter > 0) {
                isSomeonePresent = false;
                for (int i = 0; i < playersOrderList.size(); i++) {
                    if (i != playersOrderList.indexOf(player)) {
                        if (Math.floorMod(startPos, maxPos) == Math.floorMod((playersOrderList.get(i).getPlayerPos()), maxPos)) {
                            startPos--;
                            isSomeonePresent = true;
                            break;
                        }
                    }
                }
                if (!isSomeonePresent) {
                    startPos--;
                    counter--;
                }
            }
            return startPos + 1;
        }
    }

    /**
     * This method is used to check if a player has been doubled
     */
    boolean checkDoubled(String playerNick) {
        int index = playersOrderList.indexOf(getLightPlayer(playerNick));
        if (index == 0) return false;
        for (int i = 0; i < index; i++) {
            if (playersOrderList.get(i).getPlayerPos() - playersOrderList.get(index).getPlayerPos() > maxPos)
                return true;
        }
        return false;
    }


    /**
     * Updates the position of a player in the flight route based on the given steps.
     * Sorts the list of players in descending order of their positions after updating.
     * Throws an IllegalStateException if there are no players in the flight route.
     *
     * @param nick  the nickname of the player whose position needs to be updated
     * @param steps the number of steps to move the player forward or backward in the flight route
     */
    void addPlayerPos(String nick, int steps) {
        if (playersOrderList.isEmpty()) {
            logger.error("Flight board can't be empty");
        }
        LightPlayer lightPlayer = getLightPlayer(nick);
        if (lightPlayer != null) {
            int tmp = nextEmptyPosition(lightPlayer, steps);
            lightPlayer.setPlayerPos(tmp);
            playersOrderList.sort(new PositionComparator());
        } else logger.error("No players in this route");
    }

    /**
     * Retrieves the name of the player who is next in order after the specified player.
     *
     * @param nick the nickname of the current player
     * @return the nickname of the next player in the order, null if the player is the last one
     */
    @JsonIgnore
    String getNextPlayer(String nick) {
        if (playersOrderList.indexOf(getLightPlayer(nick)) == playersOrderList.size() - 1) {
            return null;
        }
        int index = playersOrderList.indexOf(getLightPlayer(nick));
        return playersOrderList.get(index + 1).getPlayerName();
    }

    /**
     * Retrieves the name of the player who is immediately prior to the specified player
     * in the order of play.
     *
     * @param nick the nickname of the current player for whom the previous player is to be retrieved
     * @return the nickname of the player who precedes the specified player in the order, null if the
     * player is the first one
     */
    @JsonIgnore
    String getPreviousPlayer(String nick) {
        if (playersOrderList.indexOf(getLightPlayer(nick)) == 0) {
            return null;
        }
        int index = playersOrderList.indexOf(getLightPlayer(nick));
        return playersOrderList.get(index - 1).getPlayerName();
    }

    /**
     * Removes a player from the flight route by their nickname.
     * Decrements the size of the flight route to reflect the removal.
     *
     * @param nick the nickname of the player to be removed
     */
    void removePlayer(String nick) {
        playersOrderList.remove(getLightPlayer(nick));
    }

    /**
     * Retrieves the name of the first player in the players order list.
     *
     * @return the name of the first player in the players order list
     */
    @JsonIgnore
    String getFirstPlayer() {
        if (playersOrderList.isEmpty()) {
            logger.error("Flight board can't be empty");
            return null;
        }
        return playersOrderList.getFirst().getPlayerName();
    }

    /**
     * Retrieves the name of the last player in the players order list.
     *
     * @return the name of the last player in the players order list
     */
    @JsonIgnore
    String getLastPlayer() {
        if (playersOrderList.isEmpty()) {
            logger.error("Flight board can't be empty");
            return null;
        }
        return playersOrderList.getLast().getPlayerName();
    }

    /**
     * Retrieves the current position of a player within the flight route based on their nickname.
     * Positions are determined by the order in the players' list, adjusted to be 1-based.
     * 1 means first, 2 second etc...
     *
     * @param nick the nickname of the player whose position is to be retrieved
     * @return the 1-based index of the player's position in the flight route,
     * or 0 if the player does not exist in the list
     */
    @JsonIgnore
    public int getPlayerPosition(String nick) {
        return playersOrderList.indexOf(getLightPlayer(nick)) + 1;
    }

    /**
     * Retrieves the actual current position of a player within the flight route based on their nickname.
     *
     * @param nick the nickname of the player whose position is to be retrieved
     * @return the position on the flight route of the chosen player
     */
    @JsonIgnore
    public int getPlayerActualPosition(String nick) {
        return playersOrderList.get(playersOrderList.indexOf(getLightPlayer(nick))).getPlayerPos();
    }

    /**
     * Method used for testing purposes
     *
     * @return a copy of the Collection containing players references
     */
    public ArrayList<LightPlayer> getPlayersOrderList() {
        return new ArrayList<>(playersOrderList);
    }


    /**
     * Gets the first starting position in the flight route.
     *
     * @return the value of the first starting position
     */
    public int getFirstStartingPos() {
        return firstStartingPos;
    }


    /**
     * Gets the second starting position for the flight route.
     *
     * @return the value of the second starting position
     */
    public int getSecondStartingPos() {
        return secondStartingPos;
    }


    /**
     * Gets the value of the third starting position in the flight route.
     *
     * @return the value of the third starting position
     */
    public int getThirdStartingPos() {
        return thirdStartingPos;
    }


    /**
     * Gets the value of the fourth starting position in the flight route.
     *
     * @return the value of the fourth starting position
     */
    public int getFourthStartingPos() {
        return fourthStartingPos;
    }

    /**
     * Gets the maximum number of steps in the flight route
     *
     * @return the value of maxPos
     */
    public int getMaxPos() {
        return maxPos;
    }

    /**
     * PositionComparator is a utility class that implements the Comparator interface
     * to compare two Player objects based on their position in descending order.
     */
    static class PositionComparator implements Comparator<LightPlayer> {
        @Override
        public int compare(LightPlayer o1, LightPlayer o2) {
            return o2.getPlayerPos() - o1.getPlayerPos();
        }
    }

    /**
     * Retrieves the LightPlayer object associated with the given player nickname.
     * Searches through the list of players to find a match based on the provided nickname.
     *
     * @param nick the nickname of the player whose corresponding LightPlayer is to be retrieved
     * @return the LightPlayer object that matches the given nickname, or null if no match is found
     */
    @JsonIgnore
    private LightPlayer getLightPlayer(String nick) {
        for (LightPlayer lightPlayer : playersOrderList) {
            if (nick.equals(lightPlayer.getPlayerName())) return lightPlayer;
        }
        return null;
    }

    /**
     * Checks if the given position conflicts with any player's current position in the flight route.
     *
     * @param position the position to be checked for conflicts
     * @return true if the position is already occupied by any player, false otherwise
     */
    private boolean findPositionConflicts(int position) {
        for (LightPlayer lightPlayer : playersOrderList) {
            if (position == lightPlayer.getPlayerPos()) return true;
        }
        return false;
    }

    @Override
    public FlightRoute clone() {
        try {
            FlightRoute clonedFlightRoute = (FlightRoute) super.clone();
            clonedFlightRoute.firstStartingPos = this.firstStartingPos;
            clonedFlightRoute.secondStartingPos = this.secondStartingPos;
            clonedFlightRoute.thirdStartingPos = this.thirdStartingPos;
            clonedFlightRoute.fourthStartingPos = this.fourthStartingPos;
            clonedFlightRoute.maxPos = this.maxPos;
            clonedFlightRoute.playersOrderList = new ArrayList<>(this.playersOrderList).stream().map(LightPlayer::clone).
                    collect(Collectors.toCollection(ArrayList::new));
            return clonedFlightRoute;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported");
            throw new RuntimeException(e);
        }
    }


}
