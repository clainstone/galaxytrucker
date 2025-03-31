package it.polimi.ingsw.model.board;

import it.polimi.ingsw.model.player.Player;
import java.util.*;
/**Represents the flightRoute, the place where rockets fly.
 * @author alessandro
 */
public class FlightRoute {
    /**
     * Represents the starting position of the first player, is always 0 in all types of games, other players that
     * join the game after the first player are assigned to a starting position that is minor than 0, in this case the
     * position is different depending on the game type
     */
    private int firstPlayerStartingPos;
    private int secondPlayerStartingPos;
    private int thirdPlayerStartingPos;
    private int fourthPlayerStartingPos;
    /**
     * In playerOrdersList indexOf(player1) < indexOf(player2) only if
     *  * player1 has an advantage over the player2. Positions of players are changed dynamically by
     *  {@link it.polimi.ingsw.model.board.FlightRoute#addPlayerPos(Player, int) addPlayerPos} function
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
        firstPlayerStartingPos = 0; //the first player is always at 0 position at the start
        if(trialRun){
            secondPlayerStartingPos = -2;
            thirdPlayerStartingPos = -3;
            fourthPlayerStartingPos = -4;
            maxPos=18;
        }
        else{
            secondPlayerStartingPos = -3;
            thirdPlayerStartingPos = -5;
            fourthPlayerStartingPos = -6;
            maxPos=24;
        }
        playersOrderList = new ArrayList<>();
    }

    /**
     * Used to set the starting position of a player right after he ended building his ship; it is invoked once for
     * each player.
     * @param player
     */
    public void setStartingPos(Player player){
        if(playersOrderList.size()==0){ //if player is the first to join the game, put it in the first position
            playersOrderList.add(player);
            player.setPlayerPos(firstPlayerStartingPos);
            player.setFirstPlayer(true);
        }
        else if(playersOrderList.size()==1){
            playersOrderList.add(player);
            player.setPlayerPos(secondPlayerStartingPos);
        }
        else if(playersOrderList.size()==2){
            playersOrderList.add(player);
            player.setPlayerPos(thirdPlayerStartingPos);
        }
        else if(playersOrderList.size()==3){
            playersOrderList.add(player);
            player.setPlayerPos(fourthPlayerStartingPos);
        }
    }

    /**
     *Private method used only in addPlayerPos
     * @param player the player whose position I want to get the information about the next free box
     * @param steps number of forward or backward steps in the FlightRoute
     * @return the index of the next empty box reachable considering other player's position
     */
    protected int nextEmptyPosition(Player player, int steps){
        int offset=0;
        int counter=steps;
        int startPos=player.getPlayerPos()+1;
        boolean isSomeonePresent = false;
        if(steps>0) {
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
                if (isSomeonePresent==false) {
                    startPos++;
                    counter--;
                }
            }
            return startPos-1;
        }
        else{
            counter=-counter;
            while(counter>0){
                for (int i = 0; i < playersOrderList.size(); i++) {
                    if(i!= playersOrderList.indexOf(player)){
                        if (startPos % maxPos == (playersOrderList.get(i).getPlayerPos()) % maxPos) {
                            startPos--;
                        }
                    }
                }
                counter--;
                startPos--;
            }
            return startPos;
        }
    }
    /**
     * This method is used to check if a player has been doubled
     */
    protected void checkDoubled(){
        for(int i=0; i<playersOrderList.size(); i++){
            for(int j=i+1; j<playersOrderList.size(); j++) {
                if (playersOrderList.get(i).getPlayerPos() - playersOrderList.get(j).getPlayerPos() > maxPos) {
                    playersOrderList.get(j).setIfDoubled(true);
                }
            }
        }
    }

    /**
     * This method is used to set the firstPlayer attribute
     */
    private void setFirstPlayer(){
        playersOrderList.get(0).setFirstPlayer(true);
        for(int i=1;i<playersOrderList.size();i++){
            playersOrderList.get(i).setFirstPlayer(false);
        }
    }

    /**
     * Modify player's position in the flightRoute.
     * @param player the player whose position I want to modify
     * @param steps number of forward or backward steps in the FlightRoute
     * @throws IllegalStateException if the flight route has no players.
     */
    public void addPlayerPos(Player player, int steps) throws IllegalStateException{
        if(playersOrderList.size()==0){
            throw new IllegalStateException("There are no players in this route");
        }
        int tmp = nextEmptyPosition(player, steps);
        player.setPlayerPos(tmp);
        int count=0;
        while(count<playersOrderList.size()){
            if(playersOrderList.get(count).getPlayerPos()>tmp) count++;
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
    protected ArrayList<Player> getPlayersOrderList(){
        return new ArrayList<>(playersOrderList);
    }



}
