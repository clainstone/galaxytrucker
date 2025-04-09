package it.polimi.ingsw.model.board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.model.player.Player;
import java.util.*;
/**Represents the flightRoute, the place where rockets fly.
 * @author alessandro
 */
public class FlightRoute {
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
     *  * player1 has an advantage over the player2. Positions of players are changed dynamically by
     *   function. Every position in the route is not module maxPos, so it can theoretically go from minus infinite to plus infinite
     */
    private ArrayList<Player> playersOrderList;
    /**
     * Represents the maximum number of slots of the flight route considering the level
     * of the game
     */
    private int maxPos;
    /**
     * Class constructor, create the flightRoute's starting positions considering the type of the game.
     * @param trialRun is true if this is a trialRun
     */
    public FlightRoute(boolean trialRun){
        firstStartingPos = 0;
        if(trialRun){
            secondStartingPos = -2;
            thirdStartingPos = -3;
            fourthStartingPos = -4;
            maxPos=18;
        }
        else{
            secondStartingPos = -3;
            thirdStartingPos = -5;
            fourthStartingPos = -6;
            maxPos=24;
        }
        playersOrderList = new ArrayList<>();
    }

    /**
     * Default constructor used by Jackson
     */
    public FlightRoute(){}


    /**
     * Sets the starting position of a player right after he ended building his ship; it is invoked once for
     * each player.
     * @param player the player that is choosing his position
     * @param positionChoosen the position that the player wants to occupy in the flightRoute, this value can go from 1 to 4
     * @throws AlreadyTakenPositionException if the player has chosen an occupied position in the flightRoute
     */
    public void setStartingPos(Player player, int positionChoosen) throws AlreadyTakenPositionException { //é necessario controllare che un giocatore non possa scegliere una posizione giá presa
        // the first player that has finished to build can either choose to be in the last position
        int effectivePositionChoosen;
        if (positionChoosen == 1)
            effectivePositionChoosen = firstStartingPos; //if the player has chosen to be the first then he occupies the 0 position in the grid
        else if (positionChoosen == 2) effectivePositionChoosen = secondStartingPos;
        else if (positionChoosen == 3) effectivePositionChoosen = thirdStartingPos;
        else effectivePositionChoosen = fourthStartingPos;
        if (playersOrderList.get(positionChoosen - 1) == null) {
            throw new AlreadyTakenPositionException("You cant start from this position, its occupied");
        }
        playersOrderList.add(positionChoosen - 1, player);
        player.setPlayerPos(effectivePositionChoosen);
    }
        /**
         *Private method used only in addPlayerPos, see rules about how are steps considered in the game
         * @param player the player whose position I want to get the information about the next free box
         * @param steps number of forward or backward steps in the FlightRoute
         * @return the index of the next empty box reachable considering other player's position
         */
        protected int nextEmptyPosition (Player player,int steps){
            int counter = steps; //counter variables represents how many steps are needed to move the player forward according to game's rules
            int startPos = player.getPlayerPos() + 1; //to start the player is temporary moved forward of one position
            boolean isSomeonePresent = false; //this is used in the next for loop to indicate if there is another player in startPos position
            if (steps > 0) {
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
        protected void checkDoubled () {
            for (int i = 0; i < playersOrderList.size(); i++) {
                for (int j = i + 1; j < playersOrderList.size(); j++) {
                    if (playersOrderList.get(i).getPlayerPos() - playersOrderList.get(j).getPlayerPos() > maxPos) {
                        playersOrderList.get(j).setIfDoubled(true);
                    }
                }
            }
        }

        /**
         * This method is used to set the firstPlayer attribute
         */
        private void setFirstPlayer () {
            playersOrderList.get(0).setFirstPlayer(true);
            for (int i = 1; i < playersOrderList.size(); i++) {
                playersOrderList.get(i).setFirstPlayer(false);
            }
        }

        /**
         * Modify player's position in the flightRoute.
         * @param player the player whose position I want to modify
         * @param steps number of forward or backward steps in the FlightRoute
         * @throws IllegalStateException if the flight route has no players.
         */
        public void addPlayerPos (Player player,int steps) throws IllegalStateException {
            if (playersOrderList.size() == 0) {
                throw new IllegalStateException("There are no players in this route");
            }
            int tmp = nextEmptyPosition(player, steps);
            player.setPlayerPos(tmp);
            int count = 0;
            while (count < playersOrderList.size()) {
                if (playersOrderList.get(count).getPlayerPos() > tmp) count++;
                else break;
            }
            playersOrderList.remove(player);
            playersOrderList.add(count, player);
            setFirstPlayer();
            checkDoubled();
        }

        /**
         * Method used for testing purposes
         * @return a copy of the Collection containing players references
         */
        protected ArrayList<Player> getPlayersOrderList () {
            return new ArrayList<>(playersOrderList);
        }

    /**
     * Gets the first starting position in the flight route.
     * @return the value of the first starting position
     */
    public int getFirstStartingPos(){
            return firstStartingPos;
        }


    /**
     * Gets the second starting position for the flight route.
     * @return the value of the second starting position
     */
    public int getSecondStartingPos(){
        return secondStartingPos;
        }


    /**
     * Gets the value of the third starting position in the flight route.
     * @return the value of the third starting position
     */
    public int getThirdStartingPos(){
        return thirdStartingPos;
        }


    /**
     * Gets the value of the fourth starting position in the flight route.
     * @return the value of the fourth starting position
     */
    public int getFourthStartingPos(){
        return fourthStartingPos;
        }


    /**
     * Gets the list of players' order in the flight route.
     * @return an ArrayList of Player objects representing the players' order.
     */
    public ArrayList<Player> getplayersOrderList () {
        return playersOrderList;
    }


    /**
     * Gets the maximum number of steps in the flightroute
     * @return the value of maxPos
     */
    public int getMaxPos() {
        return maxPos;
    }





}
