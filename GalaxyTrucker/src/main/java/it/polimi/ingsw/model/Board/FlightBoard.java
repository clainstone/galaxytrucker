package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.CustomTimer;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.Deck.*;
import it.polimi.ingsw.model.Game.*;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Player.Player;

import java.io.Serializable;
import java.util.*;

/**
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties(value = {"game", "deckMaster"})
public class FlightBoard implements Serializable {
    private SmallDeck firstDeck;
    private SmallDeck secondDeck;
    private SmallDeck thirdDeck;
    private SmallDeck fourthDeck;
    private SmallDeck gameDeck;
    private DeckMaster deckMaster;
    private int timerMaxSlots;
    private final Dice dice = new Dice(0);
    private int timerPosition;
    private Optional<Card> currentCard;
    private boolean isTrialRunFlightBoard;
    private FlightRoute flightRoute;
    private transient Game game;
    private ComponentPool componentPool;
    private final int LEVELTWODECKSIZE=12;
    private final int TRIALGAMEDECKSIZE=8;
    /**
     * FlightBoard constructor
     * @param flag describes if this is a trial game, it's set once at the start of the game.
     */
    public FlightBoard(boolean flag, Game game) {
        //it creates all game's cards
        deckMaster = new DeckMaster();
        isTrialRunFlightBoard = flag;
        currentCard = Optional.empty();
        flightRoute = new FlightRoute(isTrialRunFlightBoard); //non controllato
        this.game = game;
        //if this is a trial run it's there is no need to create smallDecks, because players use only 8 cards
        //it creates all components
        componentPool = new ComponentPool(new ArrayList<>(), new ArrayList<>()); //to be modified, it's not elegant
        if (!isTrialRunFlightBoard) {
            firstDeck = deckMaster.generateSmallDeck();
            secondDeck = deckMaster.generateSmallDeck();
            thirdDeck = deckMaster.generateSmallDeck();
            fourthDeck = deckMaster.generateSmallDeck();
            gameDeck = firstDeck.mergeWithDeck(secondDeck);
            gameDeck = gameDeck.mergeWithDeck(thirdDeck);
            gameDeck = gameDeck.mergeWithDeck(fourthDeck); //these three instructions prepare the gameDeck
            timerPosition = 1;
            timerMaxSlots = 3;
        } else {
            // if the game is a trial game smallDecks and timer are not used
            gameDeck = deckMaster.generateTrialDeck();
        }
    }

    /**
     * Default constructor for the FlightBoard class.
     * Used by Jackson framework
     */
    public FlightBoard() {
    }

    //There is no need to create a getter of the fourth smallDeck because it remains secret

    /**
     * Getter of the firstDeck
     *
     * @return the first deck
     */
    public SmallDeck getFirstDeck() {
        return firstDeck;
    }

    /**
     * Sets the first deck used in the flight board.
     *
     * @param firstDeck the SmallDeck instance to set as the first deck
     */
    public void setFirstDeck(SmallDeck firstDeck) {
        this.firstDeck = firstDeck;
    }

    /**
     * Getter of the secondDeck
     *
     * @return the second deck
     */
    public SmallDeck getSecondDeck() {
        return secondDeck;
    }

    /**
     * Sets the second deck used in the flight board.
     *
     * @param secondDeck the SmallDeck instance to set as the second deck
     */
    public void setSecondDeck(SmallDeck secondDeck) {
        this.secondDeck = secondDeck;
    }

    /**
     * Getter of the thirdDeck
     *
     * @return the third deck
     */
    public SmallDeck getThirdDeck() {
        return thirdDeck;
    }

    /**
     * Sets the third deck used in the FlightBoard.
     *
     * @param thirdDeck the SmallDeck instance to set as the third deck
     */
    public void setThirdDeck(SmallDeck thirdDeck) {
        this.thirdDeck = thirdDeck;
    }

    /**
     * Gettter of the fourthDeck
     *
     * @return the fourth deck
     */
    public SmallDeck getFourthDeck() {
        return fourthDeck;
    }

    /**
     * Sets the fourth deck used in the FlightBoard.
     *
     * @param fourthDeck the SmallDeck instance to set as the fourth deck
     */
    public void setFourthDeck(SmallDeck fourthDeck) {
        this.fourthDeck = fourthDeck;
    }


    public SmallDeck getGameDeck() {
        return gameDeck;
    }

    /**
     * @return the position of the timer on the FlightBoard
     */
    public int getTimerPosition() {
        return timerPosition;
    }

    /**
     * Sets the position of the timer on the FlightBoard
     *
     * @param timerPosition the position to set the timer to
     */

    public void setTimerPosition(int timerPosition) {
        this.timerPosition = timerPosition;
    }

    /**
     * Retrieves the current value of the dice associated with the FlightBoard.
     * @return the current value of the dice as an integer
     */
    public synchronized int getDiceValue(){
       return dice.getCurrValue();
    }

    /**
     * Rolls the dice associated with the FlightBoard.
     * This initiates a roll action on the dice object, updating its current state.
     */
    public void rollDice(){
        dice.rollDice();
    }


    public Dice getDice(){
        return dice;
    }


    /**
     * Setter of the current Card
     *
     * @param card represents the Card that has just been drawn
     */
    public void setCurrentCard(Card card) {
        currentCard = Optional.of(card);
    }

    /**
     * Getter of the current Card
     *
     * @return the optional of the current Card
     */
    public Optional<Card> getCurrentCard() {
        return currentCard;
    }

    /**
     * Getter of the FlightRoute
     *
     * @return the game's FlightRoute
     */
    public FlightRoute getFlightRoute() {
        return flightRoute;
    }

    /**
     * Sets the flight route for the current FlightBoard instance.
     *
     * @param flightRoute the FlightRoute instance to be set for this FlightBoard
     */
    public void setFlightRoute(FlightRoute flightRoute) {
        this.flightRoute = flightRoute;
    }

    /**
     * Getter of the current game
     *
     * @return the current game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Sets the game instance for the FlightBoard. This method is used to associate a specific
     * game instance with the current FlightBoard.
     *
     * @param game the Game instance to be set for the FlightBoard
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Getter of the board's max timer's slots
     * * @return timer's max slots
     */
    public int getTimerMaxSlots() {
        return timerMaxSlots;
    }

    /**
     * Sets the maximum number of slots available for the timer on the FlightBoard.
     *
     * @param timerMaxSlots the maximum number of slots to be set for the timer
     */
    public void setTimerMaxSlots(int timerMaxSlots) {
        this.timerMaxSlots = timerMaxSlots;
    }


    /**
     * Getter of isTrialRunFlightBoard attribute
     */
    public boolean getIsTrialRunFlightBoard() {
        return isTrialRunFlightBoard;
    }

    /**
     * @return
     */
    public ComponentPool getComponentPool() {
        return componentPool;
    }

    /**
     * Getter for the deckMaster attribute.
     *
     * @return the DeckMaster instance associated with the FlightBoard
     */
    public DeckMaster getDeckMaster() {
        return deckMaster;
    }

    public synchronized void setStartingPos(Player player, int positionChosen) throws AlreadyTakenPositionException, InvalidIndexException {
        if (!(positionChosen > 0 && positionChosen <= game.getPlayerNickList().size())) {
            throw new InvalidIndexException("Invalid parameter");
        }
        flightRoute.setStartingPos(player.getNickname(), positionChosen);
    }

    /**
     * Updates the position of a player in the flight route based on the given steps.
     * Sorts the list of players in descending order of their positions after updating.
     * Throws an IllegalStateException if there are no players in the flight route.
     *
     * @param playerNick  the nickname of the player whose position needs to be updated
     * @param pos the number of steps to move the player forward or backward in the flight route
     */
    public synchronized void addPlayerPos(String playerNick, int pos){
        flightRoute.addPlayerPos(playerNick, pos);
    }

    /**
     * Retrieves the name of the player who is next in order after the specified player.
     * @param nick the nickname of the current player
     * @return the nickname of the next player in the order, null if the player is the last one
     */
    public synchronized String getNextPlayer(String nick){
        return flightRoute.getNextPlayer(nick);
    }
    /**
     * Retrieves the name of the player who is immediately prior to the specified player
     * in the order of play.
     * @param nick the nickname of the current player for whom the previous player is to be retrieved
     * @return the nickname of the player who precedes the specified player in the order, null if the
     * player is the first one
     */
    public synchronized String getPreviousPlayer(String nick){
        return flightRoute.getPreviousPlayer(nick);
    }

    /**
     * Removes a player from the flight route by their nickname.
     * Decrements the size of the flight route to reflect the removal.
     * @param nick the nickname of the player to be removed
     */
    public synchronized void removePlayer(String nick){
        flightRoute.removePlayer(nick);
    }

    /**
     * Retrieves the name of the first player in the players order list.
     * @return the name of the first player in the players order list
     */
    public synchronized String getFirstPlayer(){
        return flightRoute.getFirstPlayer();
    }

    /**
     * Retrieves the name of the last player in the players order list.
     * @return the name of the last player in the players order list
     */
    public synchronized String getLastPlayer(){
        return flightRoute.getLastPlayer();
    }

    /**
     * Retrieves the current position of a player within the flight route based on their nickname.
     * Positions are determined by the order in the players' list, adjusted to be 1-based.
     * @param nick the nickname of the player whose position is to be retrieved
     * @return the 1-based index of the player's position in the flight route,
     *         or 0 if the player does not exist in the list
     */
    public synchronized int getPlayerPosition(String nick){
        return flightRoute.getPlayerPosition(nick);
    }

    public int getStartDeckSize(){
        if(isTrialRunFlightBoard) return TRIALGAMEDECKSIZE;
        else return LEVELTWODECKSIZE;
    }

    public synchronized boolean checkDoubled(Player player) {
        return flightRoute.checkDoubled(player.getNickname());
    }
}


