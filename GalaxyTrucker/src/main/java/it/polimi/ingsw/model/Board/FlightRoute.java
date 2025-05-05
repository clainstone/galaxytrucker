package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.model.Player.Player;

import javax.swing.text.Position;
import java.io.Serializable;
import java.util.*;

/**
 * Represents the flightRoute, the place where rockets fly.
 *
 * @author alessandro
 */

public class FlightRoute implements Serializable {
    private int sizeroute;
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
    private ArrayList<Player> playersOrderList;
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
        sizeroute = 0;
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
        for (int i = 0; i < 4; i++) {
            playersOrderList.add(null);
        }


    }

    /**
     * Default constructor used by Jackson
     */
    public FlightRoute() {
    }


    /**
     * Sets the starting position of a player right after he ended building his ship; it is invoked once for
     * each player.
     *
     * @param player         the player that is choosing his position
     * @param positionChosen the position that the player wants to occupy in the flightRoute, this value can go from 1 to 4
     * @throws AlreadyTakenPositionException if the player has chosen an occupied position in the flightRoute
     */
    public void setStartingPos(Player player, int positionChosen) throws AlreadyTakenPositionException { //é necessario controllare che un giocatore non possa scegliere una posizione giá presa
        // the first player that has finished to build can either choose to be in the last position
        int effectivePositionChosen;
        if (positionChosen == 1)
            effectivePositionChosen = firstStartingPos; //if the player has chosen to be the first then he occupies the 0 position in the grid
        else if (positionChosen == 2) effectivePositionChosen = secondStartingPos;
        else if (positionChosen == 3) effectivePositionChosen = thirdStartingPos;
        else effectivePositionChosen = fourthStartingPos;
        if(playersOrderList.get(positionChosen-1) != null) {
            throw new AlreadyTakenPositionException("You can't start from this position, its occupied");}
        playersOrderList.set(positionChosen - 1, player);
        sizeroute++;
        player.setPlayerPos(effectivePositionChosen);
    }

    /**
     * Private method used only in addPlayerPos, see rules about how are steps considered in the game
     *
     * @param player the player whose position I want to get the information about the next free box
     * @param steps  number of forward or backward steps in the FlightRoute
     * @return the index of the next empty box reachable considering other player's position
     */
    protected int nextEmptyPosition(Player player, int steps) {
        int counter = steps; //counter variables represents how many steps are needed to move the player forward according to game's rules
        boolean isSomeonePresent = false; //this is used in the next for loop to indicate if there is another player in startPos position
        if (steps > 0) {
            int startPos = player.getPlayerPos() + 1;//to start the player is temporary moved forward of one position
            while (counter > 0) {
                isSomeonePresent = false;
                for (int i = 0; i < sizeroute; i++) {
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
                for (int i = 0; i < sizeroute; i++) {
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
    public boolean checkDoubled(Player player) {
        int index = playersOrderList.indexOf(player);
        if (index == 0) return false;
        for (int i = 0; i < index; i++) {
            if (playersOrderList.get(i).getPlayerPos() - playersOrderList.get(index).getPlayerPos() > maxPos)
                return true;
        }
        return false;
    }

    /**
     * This method is used to set the firstPlayer attribute
     */
    private void setFirstPlayer() {
        playersOrderList.getFirst().setFirstPlayer(true);
        for (int i = 1; i < sizeroute; i++) {
            playersOrderList.get(i).setFirstPlayer(false);
        }
    }

    /**
     * Modify player's position in the flightRoute.
     *
     * @param player the player whose position I want to modify
     * @param steps  number of forward or backward steps in the FlightRoute
     * @throws IllegalStateException if the flight route has no players.
     */
    public void addPlayerPos(Player player, int steps) throws IllegalStateException {
        if (playersOrderList.isEmpty()) {
            throw new IllegalStateException("There are no players in this route");
        }
        int tmp = nextEmptyPosition(player, steps);
        player.setPlayerPos(tmp);
        playersOrderList.sort(new PositionComparator());
    }

    public boolean isLastPlayer(Player player) {
        return playersOrderList.indexOf(player) == sizeroute - 1;
    }

    public boolean isFirstPlayer(Player player) {
        return playersOrderList.indexOf(player) == 0;
    }

    public Player getNextPlayer(Player player) throws IndexOutOfBoundsException {
        if(playersOrderList.indexOf(player) == sizeroute - 1) {
            throw new IndexOutOfBoundsException("This is the last player");
        }
        int index = playersOrderList.indexOf(player);
        return playersOrderList.get(index + 1);
    }

    public Player getPreviousPlayer(Player player) throws IndexOutOfBoundsException {
        if(playersOrderList.indexOf(player) == 0) {
            throw new IndexOutOfBoundsException("This is the first player");
        }
        int index = playersOrderList.indexOf(player);
        return playersOrderList.get(index - 1);
    }

    public void removePlayer(Player player) {
        playersOrderList.remove(player);
        sizeroute-=1;
    }

    public Player getFirstPlayer() {
        return playersOrderList.getFirst();
    }

    public int getPlayerPosition(Player player) {
        return playersOrderList.indexOf(player)+1;
    }

    /**
     * Method used for testing purposes
     *
     * @return a copy of the Collection containing players references
     */
    public ArrayList<Player> getPlayersOrderList() {
        return new ArrayList<>(playersOrderList);
    }

    public ArrayList<Player> getReversedPlayersOrderList() {
        ArrayList<Player> copy = new ArrayList<>(playersOrderList);
        Collections.reverse(copy);
        return copy;
    }

    /**
     * Sets the list of players in a specified order for the game.
     *
     * @param playersOrderList the list of players in the desired order
     */
    public void setPlayersOrderList(ArrayList<Player> playersOrderList) {
        this.playersOrderList = new ArrayList<>(playersOrderList);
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

    public int getSizeroute(){
        return this.sizeroute;
    }
    /**
     * Gets the maximum number of steps in the flightroute
     *
     * @return the value of maxPos
     */
    public int getMaxPos() {
        return maxPos;
    }


    /**
     * Updates the reference of a specific player in the playersOrderList.
     * @param player the player whose reference needs to be updated in the playersOrderList
     */
    public void updatePlayerReference(Player player) {
        int i=0;
        for(Player p : playersOrderList) {
            if(p.getNickname().equals(player.getNickname())) {
                playersOrderList.set(i, player);
            }
            i++;
        }
    }

    /**
     * PositionComparator is a utility class that implements the Comparator interface
     * to compare two Player objects based on their position in descending order.
     */
    class PositionComparator implements Comparator<Player> {
        @Override
        public int compare(Player o1, Player o2) {
            return o2.getPlayerPos() - o1.getPlayerPos();
        }
    }

}
