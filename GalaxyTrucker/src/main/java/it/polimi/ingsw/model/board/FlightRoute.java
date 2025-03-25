package it.polimi.ingsw.model.board;

import it.polimi.ingsw.model.player.Player;
import java.util.*;
/**Represents the flightRoute, the place where rockets fly. In playerPositions indexOf(player1)<indexOf(player2) only if
 * player1 has an advantage over the player2.
 * @author alessandro
 */
public class FlightRoute {
    private int firstPlayerStartingPos;
    private int secondPlayerStartingPos;
    private int thirdPlayerStartingPos;
    private int fourthPlayerStartingPos;
    private ArrayList<Player> playersOrderList;
    private int maxPos;

    /**
     * Class constructor, create the flightRoute's starting positions considering the type of the game.
     * @param trialRun is true if this is a trialRun
     */
    public FlightRoute(boolean trialRun){
        firstPlayerStartingPos = 0;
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
        if(playersOrderList.size()==0){
            playersOrderList.add(player);
            player.setPlayerPos(firstPlayerStartingPos);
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
     *Private method used only in @link addPlayerPos
     * @param player the player whose position I want to get the information about the next free box
     * @param steps number of forward or backward steps in the FlightRoute
     * @return the next empty box reachable considering other player's position
     */
    private int nextEmptyPosition(Player player, int steps){
        int offset=0;
        int counter=steps;
        int startPos=player.getPlayerPos();
        if(steps>0) {
            while (counter > 0) {
                for (int i = 0; i < playersOrderList.size(); i++) {
                    if (i != playersOrderList.indexOf(player)) {
                        if (startPos % maxPos == (playersOrderList.get(i).getPlayerPos()) % maxPos) {
                            startPos++;
                        }
                    }
                    i++;
                }
                startPos++;
                counter--;
            }
            return startPos;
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
                    i++;
                }
                counter--;
                startPos--;
            }
            return startPos;
        }
    }
    /**
     * Modify player's position in the flightRoute
     * @param player the player whose position I want to modify
     * @param steps number of forward or backward steps in the FlightRoute
     */
    public void addPlayerPos(Player player, int steps){
        int tmp = nextEmptyPosition(player, steps);
        player.setPlayerPos(tmp);
        int count=0;
        while(count<maxPos){
            if(playersOrderList.get(count).getPlayerPos()>tmp) count++;
            else break;
        }
        playersOrderList.add(count, player);
    }
}
