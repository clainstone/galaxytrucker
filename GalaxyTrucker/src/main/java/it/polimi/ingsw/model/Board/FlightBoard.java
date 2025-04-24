package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.Deck.*;
import it.polimi.ingsw.model.Game.*;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Player.Player;

import java.util.*;

/**
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties(value = {"game", "deckMaster"})
public class FlightBoard {
    private SmallDeck firstDeck;
    private SmallDeck secondDeck;
    private SmallDeck thirdDeck;
    private SmallDeck fourthDeck;
    private SmallDeck gameDeck;
    private DeckMaster deckMaster;
    private CustomTimer customTimer;
    private int timerMaxSlots;
    private Dice dice;
    private int timerPosition;
    private Optional<Card> currentCard;
    private boolean isTrialRunFlightBoard;
    private FlightRoute flightRoute;
    private Game game;
    private ComponentPool componentPool;

    /**
     * FlightBoard constructor
     *
     * @param flag describes if this is a trial game, it's set once at the start of the game.
     */
    public FlightBoard(boolean flag, Game game) {
        //it creates all game's cards
        deckMaster = new DeckMaster();
        isTrialRunFlightBoard = flag;
        dice = new Dice();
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
            customTimer = new CustomTimer(this, 20000); //need to be modified in the constructor,timer duration is set here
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
     * Getter of the timer object
     *
     * @return the timer instance of this game
     */
    public CustomTimer getTimer() {
        return customTimer;
    }

    public void setTimer(CustomTimer customTimer) {
        this.customTimer = customTimer;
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
     * @return the game's dice, it can be used multiple times as if there were multiple dice
     */
    public Dice getDice() {
        return dice;
    }

    /**
     * Sets the dice for the FlightBoard.
     *
     * @param dice the Dice instance to set for the FlightBoard
     */
    public void setDice(Dice dice) {
        this.dice = dice;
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

    public void setStartingPos(Player player, int positionChosen) throws AlreadyTakenPositionException, InvalidIndexException {
        if (!(positionChosen > 0 && positionChosen <= game.getPlayerNickList().size())) {
            throw new InvalidIndexException("Invalid parameter");
        }
        flightRoute.setStartingPos(player, positionChosen);
    }

    public boolean checkDoubled(Player player) {
        return flightRoute.checkDoubled(player);
    }
}


