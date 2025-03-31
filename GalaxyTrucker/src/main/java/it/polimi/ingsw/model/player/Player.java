package it.polimi.ingsw.model.player;

import java.util.*;
import it.polimi.ingsw.model.player.*;
import it.polimi.ingsw.model.Ship.*;
/**
 * Player class
 * @author Alessandro Palliccia
 * */
public class Player {
    private String nickname;
    private PlayerState playerState;
    private boolean playerIsOnline;
    private RocketColor rocketColor;
    private int credits;
    private boolean firstPlayer;
    private int playerPos;
    private boolean droppedOut;
    private Ship ship;
    private PlayerHand hand;
    /**
     * Indicate if the player has been doubled during the activation of a card. If this flag is true right after
     * the end of the activation of a card, the player is eliminated
     */
    private boolean potentiallyDead;
    /**
     * Class constructor
     * @param nickname the nickname of the player
     * @param rocketColor the rocket color assigned to the player in the lobby
     * */
    public Player(String nickname, RocketColor rocketColor){ //nickname is checked in the controller
        this.nickname = nickname;
        playerState=PlayerState.BUILDING;
        playerIsOnline=true;
        this.rocketColor=rocketColor;
        firstPlayer=false;
        playerPos=0;
        droppedOut=false;
        ship=new Ship(); //da finire una volta scritto il costruttore di Ship
        hand = new PlayerHand(); //da finire una volta scritto il costruttore di PlayerHand
    }

    /**
     *
     * @return if a player is online
     */
    public boolean isOnline(){
        if(playerIsOnline) return true;
        else return false;
    }

    /**
     * Getter of the player's name
     * @return a copy of the player's nickname*/
    public String getNickname(){
        return new String(nickname);
    }

    /**
     *
     * @return if this is the first player on the flight track
     */
    public boolean isFirstPlayer(){
        if(firstPlayer) return true;
        else return false;
    }

    /**
     * Setter for setFirstPlayer attribute
     * @param firstPlayer
     */
    public void setFirstPlayer(boolean firstPlayer){
        this.firstPlayer=firstPlayer;
    }

    /**
     *
     * @return the amount of credits of the player
     */
    public int getCredits(){
        return credits;
    }

    /**
     *Add credits passed in input to the current amount of credits
     * @param credits the amount of credits to sum to the current amount
     */
    public void addCredits(int credits){
        this.credits+=credits;
        return;
    }

    /**
     *
     * @return the state of the player
     */
    public PlayerState getPlayerState(){
        return playerState;
    }

    /**
     *
     * @param pos the position that I want to assign to the player
     */
    public void setPlayerPos(int pos){
        playerPos=pos;
        return;
    }

    /**
     *
     * @return the current position of the player in the flight track
     */
     public int getPlayerPos(){
        return playerPos;
     }

    /**
     *
     * @return the reference to the ship of the player
     */
     public Ship getShip(){
         return ship;
     }

    /**
     *
     * @return if the player is not connected to the game right now
     */
     public boolean isDroppedOut(){
         if(droppedOut) return true;
         else return false;
     }

    /**
     * @return the hand of the player
     */
    public PlayerHand getPlayerHand()
    {
         return hand;
    }

    /**
     * Getter of doubled attribute
     * @return if the player has been doubled
     */
    public boolean getIfDoubled(){
        return potentiallyDead;
    }

    /**
     * Setter of doubled attribute
     * @param flag is true if the player has been doubled
     */
    public void setIfDoubled(boolean flag){
        potentiallyDead=flag;
    }



}
