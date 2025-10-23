package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Deck.DeckMaster;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Alessandro Palliccia
 */
@JsonIgnoreProperties(value = {"game", "deckMaster", "firstDeck", "secondDeck", "thirdDeck", "fourthdeck", "gameDeck"})
public class FlightBoard implements Serializable, DtoTransformingCloneable, DtoStateConvertible {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(FlightBoard.class);
    private final int timerMaxSlots = 3;
    private final int LEVELTWODECKSIZE = 12;
    private final int TRIALGAMEDECKSIZE = 8;
    private final int LEVEL_TWO_SMALL_DECK_SIZE = 3;
    private transient SmallDeck firstDeck;
    private transient SmallDeck secondDeck;
    private transient SmallDeck thirdDeck;
    private transient SmallDeck fourthDeck;
    private transient SmallDeck gameDeck;
    private transient DeckMaster deckMaster;
    private SmallDeckDTO firstDeckDTO;
    private SmallDeckDTO secondDeckDTO;
    private SmallDeckDTO thirdDeckDTO;
    private SmallDeckDTO fourthDeckDTO;
    private SmallDeckDTO gameDeckDTO;
    private Dice dice;
    private boolean isTrialRunFlightBoard;
    private FlightRoute flightRoute;
    private transient Game game;
    private ComponentPool componentPool;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * FlightBoard constructor
     *
     * @param flag describes if this is a trial game, it's set once at the start of the game.
     */
    public FlightBoard(boolean flag, Game game) {
        //it creates all game's cardsLevelTwo
        deckMaster = new DeckMaster(flag);
        isTrialRunFlightBoard = flag;
        flightRoute = new FlightRoute(isTrialRunFlightBoard); //non controllato
        this.game = game;
        this.dice = new Dice();
        //if this is a trial run it's there is no need to create smallDecks, because players use only 8 cardsLevelTwo
        //it creates all components
        componentPool = new ComponentPool(new ArrayList<>(), new ArrayList<>());
        if (!isTrialRunFlightBoard) {

            firstDeck = deckMaster.generateSmallDeck();
            secondDeck = deckMaster.generateSmallDeck();
            thirdDeck = deckMaster.generateSmallDeck();
            fourthDeck = deckMaster.generateSmallDeck();

            //This method returns a (shallow)copy of merged deck
            gameDeck = firstDeck.mergeWithDeck(SmallDeck.createEmpty());
            gameDeck = gameDeck.mergeWithDeck(secondDeck);
            gameDeck = gameDeck.mergeWithDeck(thirdDeck);
            gameDeck = gameDeck.mergeWithDeck(fourthDeck); //these three instructions prepare the gameDeck

            //Bug report in case of invalid deck sizes.
            if (firstDeck.size() != LEVEL_TWO_SMALL_DECK_SIZE || secondDeck.size() != LEVEL_TWO_SMALL_DECK_SIZE || thirdDeck.size() != LEVEL_TWO_SMALL_DECK_SIZE || fourthDeck.size() != LEVEL_TWO_SMALL_DECK_SIZE) {
                logger.error("First deck size :" + firstDeck.size() + "," + " second deck size:" + secondDeck.size() + "," + " third deck size:" + thirdDeck.size() + "," + " fourth deck size:" + fourthDeck.size());
            }
        } else {
            // if the game is a trial game smallDecks and timer are not used
            gameDeck = deckMaster.getTrialDeck();
        }
    }

    /**
     * class constructor with no arguments
     */
    public FlightBoard() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Rolls the dice associated with the FlightBoard.
     * This initiates a roll action on the dice object, updating its current state.
     */
    public void rollDice() {
        dice.rollDice();
    }

    /**
     * Sets the starting position for a player in the flight route. This method ensures that
     * the position chosen is valid and not already occupied by another player. If the position
     * is available, the player is added to the flight route, and the list of players is sorted
     * based on their positions.
     *
     * @param player         the player whose starting position needs to be set: a Player instance.
     * @param positionChosen the desired starting position for the player (1-based index): 1 means first, 2 means second
     *                       and so on...
     * @throws AlreadyTakenPositionException if the chosen position is already occupied by another player
     */
    public void setStartingPos(Player player, int positionChosen) throws AlreadyTakenPositionException, InvalidIndexException {
        if (!(positionChosen > 0 && positionChosen <= game.getActivePlayerList().size())) {
            throw new InvalidIndexException("Invalid attribute");
        }
        flightRoute.setStartingPos(player.getNickname(), positionChosen);
    }

    /**
     * Updates the position of a player in the flight route based on the given steps.
     * Sorts the list of players in descending order of their positions after updating.
     * Throws an IllegalStateException if there are no players in the flight route.
     *
     * @param playerNick the nickname of the player whose position needs to be updated
     * @param pos        the number of steps to move the player forward or backward in the flight route
     */
    public void addPlayerPos(String playerNick, int pos) {
        flightRoute.addPlayerPos(playerNick, pos);
    }

    //There is no need to create a getter of the fourth smallDeck because it remains secret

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
        return flightRoute.getPlayerPosition(nick);
    }

    public boolean checkDoubled(Player player) {
        return flightRoute.checkDoubled(player.getNickname());
    }

    /**
     * Removes a specific ShipComponent from the pool of uncovered tiles.
     *
     * @param index the position in the pool of uncovered tiles of the ShipComponent to be removed
     * @throws IndexOutOfBoundsException if the index position given is bigger than the number of tiles present in the pool of uncovered tiles
     */
    public ShipComponent removeUncoveredComponent(int index) throws InvalidIndexException {
        return componentPool.removeUncoveredComponent(index);
    }

    /**
     * Uncovers a randomly selected component from the pool of covered tiles.
     *
     * @return the {@link ShipComponent} that was removed from the pool of covered tiles
     * @throws EmptyComponentPoolException if there are no components available in the covered tiles pool
     */
    public ShipComponent uncoverCoveredComponent() throws EmptyComponentPoolException {
        return componentPool.uncoverCoveredComponent();
    }

    /**
     * Adds a specific ShipComponent to the pool of uncovered tiles.
     *
     * @param tile the {@link ShipComponent} to be added to the uncovered tiles pool
     */
    public void addUncoveredTile(ShipComponent tile) {
        componentPool.addUncoveredTile(tile);
    }

    /**
     * Removes and retrieves a starter cabin of the specified color from the pool of starter cabins.
     *
     * @param color The {@link RocketColor} of the starter cabin to retrieve.
     * @return The {@link ShipComponent} representing the starter cabin of the specified color.
     * @throws RuntimeException if a cabin of the specified color is not found.
     */
    public ShipComponent removeAndGetStarterCabin(RocketColor color) {
        return componentPool.removeAndGetStarterCabin(color);
    }

    /**
     * Removes a player from the flight route by their nickname.
     * Decrements the size of the flight route to reflect the removal.
     *
     * @param nick the nickname of the player to be removed
     */
    public void removePlayer(String nick) {
        flightRoute.removePlayer(nick);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Getter of the firstDeck
     *
     * @return the first deck
     */
    public SmallDeck getFirstDeck() {
        return firstDeck;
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
     * Getter of the thirdDeck
     *
     * @return the third deck
     */
    public SmallDeck getThirdDeck() {
        return thirdDeck;
    }

    public SmallDeck getGameDeck() {
        return gameDeck;
    }

    /**
     * Retrieves the current value of the dice associated with the FlightBoard.
     *
     * @return the current value of the dice as an integer
     */
    @JsonIgnore
    public int getDiceValue() {
        return dice.getCurrValue();
    }

    public Dice getDice() {
        return dice;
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
     * Getter of the current game
     *
     * @return the current game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Getter of the board's max timer's slots
     * * @return timer's max slots
     */
    public int getTimerMaxSlots() {
        return timerMaxSlots;
    }

    /**
     * Getter of isTrialRunFlightBoard attribute
     */
    public boolean getIsTrialRunFlightBoard() {
        return isTrialRunFlightBoard;
    }

    /**
     * Retrieves the component pool associated with the FlightBoard.
     *
     * @return the ComponentPool instance that is part of this FlightBoard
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

    public List<String> getPlayersOrderNicknameList() {
        return flightRoute.getPlayersOrderNicknameList();
    }

    /**
     * Gets the starting deck size depending on the type of the game chosen by the first player
     *
     * @return the starting deck size for this type of game
     */
    @JsonIgnore
    public int getStartDeckSize() {
        if (isTrialRunFlightBoard) return TRIALGAMEDECKSIZE;
        else return LEVELTWODECKSIZE;
    }

//*================================SETTERS AREA==================================*/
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
     * Setter FirstDeck.
     *
     * @param firstDeck
     */
    public void setFirstDeck(SmallDeck firstDeck) {
        this.firstDeck = firstDeck;
    }

    /**
     * Setter SecondDeck.
     *
     * @param secondDeck
     */
    public void setSecondDeck(SmallDeck secondDeck) {
        this.secondDeck = secondDeck;
    }

    /**
     * Setter ThirdDeck.
     *
     * @param thirdDeck
     */
    public void setThirdDeck(SmallDeck thirdDeck) {
        this.thirdDeck = thirdDeck;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * the method clones the flight board and clones all the four decks, the game deck, the dice and the component pool.
     *
     * @return clone returns the flight board's clone
     */
    @Override
    public FlightBoard clone() {
        toDTO();

        try {
            FlightBoard clone = (FlightBoard) super.clone();
            if (firstDeckDTO != null) clone.firstDeckDTO = firstDeckDTO.clone();
            if (secondDeckDTO != null) clone.secondDeckDTO = secondDeckDTO.clone();
            if (thirdDeckDTO != null) clone.thirdDeckDTO = thirdDeckDTO.clone();
            if (fourthDeckDTO != null) clone.fourthDeckDTO = fourthDeckDTO.clone();
            if (gameDeckDTO != null) clone.gameDeckDTO = gameDeckDTO.clone();
            if (dice != null) clone.dice = dice.clone();
            if (flightRoute != null) clone.flightRoute = flightRoute.clone();
            if (componentPool != null) clone.componentPool = componentPool.clone();
            clone.isTrialRunFlightBoard = isTrialRunFlightBoard;

            if (firstDeck != null) clone.firstDeck = firstDeck.clone();
            if (secondDeck != null) clone.secondDeck = secondDeck.clone();
            if (thirdDeck != null) clone.thirdDeck = thirdDeck.clone();
            if (fourthDeck != null) clone.fourthDeck = fourthDeck.clone();
            if (gameDeck != null) clone.gameDeck = gameDeck.clone();
            if (deckMaster != null) clone.deckMaster = deckMaster.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException("Failed to clone FlightBoard", e);
        }
    }

    /**
     * is the four decks are not null this method class the DTO for each of them
     */
    @Override
    public void toDTO() {
        if (firstDeck != null) firstDeckDTO = firstDeck.getDTO();
        if (secondDeck != null) secondDeckDTO = secondDeck.getDTO();
        if (thirdDeck != null) thirdDeckDTO = thirdDeck.getDTO();
        if (fourthDeck != null) fourthDeckDTO = fourthDeck.getDTO();
        gameDeckDTO = gameDeck.getDTO();
    }

    /**
     * this method sets for each of the four deck its Entity based on if they are null or not
     */
    @Override
    public void toEntity() {
        if (firstDeckDTO != null) firstDeck = firstDeckDTO.getEntity();
        if (secondDeckDTO != null) secondDeck = secondDeckDTO.getEntity();
        if (thirdDeckDTO != null) thirdDeck = thirdDeckDTO.getEntity();
        if (fourthDeckDTO != null) fourthDeck = fourthDeckDTO.getEntity();
        gameDeck = gameDeckDTO.getEntity();
    }
}


