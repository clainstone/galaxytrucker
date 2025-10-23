package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightBoardTest {
    private Game game;
    private Player p1, p2;
    private FlightBoard flightBoardTrial, flightBoardStd;

    @BeforeEach
    void setUp() throws Exception {
        p1 = TestUtils.createPlayer("Player1");
        p2 = TestUtils.createPlayer("Player2");
        game = TestUtils.createGame(List.of(p1, p2), List.of(RocketColor.RED, RocketColor.BLUE));
        flightBoardStd = new FlightBoard(false, game);
        game.setFlightBoard(flightBoardStd);
        TestUtils.populateCoveredPoolFromJson(game);
        flightBoardTrial = new FlightBoard(true, game);
    }


    /**
     * Verifies that in the standard constructor:
     * The first small deck contains exactly 3 cards.
     * The combined gameDeck contains 12 cards.
     */
    @Test
    void constructor_FlightBoardTest() {
        assertEquals(3, flightBoardStd.getFirstDeck().size());
        assertEquals(12, flightBoardStd.getGameDeck().size());
    }

    /**
     * Verifies that in the trial constructor:
     * No small decks are initialized.
     * The gameDeck contains exactly 8 trial cards.
     */
    @Test
    void constructorTrial_FlightBoardTest() {
        assertNull(flightBoardTrial.getFirstDeck());
        assertEquals(8, flightBoardTrial.getGameDeck().size());
    }

    /**
     * Rolls the dice and asserts that the resulting value is between 2 and 12 inclusive.
     */
    @Test
    void diceRollTest() {
        flightBoardStd.rollDice();
        int value = flightBoardStd.getDiceValue();
        assertTrue(value >= 2 && value <= 12);
    }

    /**
     * Sets valid starting positions for two players and
     * checks that the flight route order is updated correctly.
     */
    @Test
    void setStartingPos_validPosition() throws Exception {
        flightBoardStd.setStartingPos(p1, 2);
        flightBoardStd.setStartingPos(p2, 1);
        var order = flightBoardStd.getPlayersOrderNicknameList();
        assertEquals(List.of("Player2", "Player1"), order);
    }


    /**
     * Asserts that setStartingPos throws:
     * InvalidIndexException when index is out of range.
     * AlreadyTakenPositionException when position is already occupied.
     */
    @Test
    void setStartingPos_Throws() throws Exception {
        assertThrows(InvalidIndexException.class, () -> flightBoardStd.setStartingPos(p1, 0));
        flightBoardStd.setStartingPos(p1, 1);
        assertThrows(AlreadyTakenPositionException.class, () -> flightBoardStd.setStartingPos(p2, 1));
    }


    /**
     * After setting initial positions, moves a player forward by steps
     * and verifies that the player's new position is as expected.
     */
    @Test
    void addPlayerPos_movesPlayerCorrectly() throws Exception {
        flightBoardStd.setStartingPos(p1, 1);
        flightBoardStd.setStartingPos(p2, 2);
        flightBoardStd.addPlayerPos(p1.getNickname(), 2);
        assertEquals(1, flightBoardStd.getPlayerPosition(p1.getNickname()));
    }

    /**
     * Uncovers a component, adds it to the uncovered pool, removes it,
     * and asserts that the uncovered pool size decreases by one.
     */
    @Test
    void componentPool_uncoverAndRemove() throws Exception {
        ArrayList<ShipComponent> covered = flightBoardStd.getComponentPool().getCoveredTiles();
        ShipComponent uncoveredComp = covered.getFirst();
        flightBoardStd.addUncoveredTile(uncoveredComp);

        int before = flightBoardStd.getComponentPool().getUncoveredTiles().size();
        ShipComponent comp = flightBoardStd.removeUncoveredComponent(Integer.parseInt(uncoveredComp.getId()));
        assertNotNull(comp);
        assertEquals(before - 1, flightBoardStd.getComponentPool().getUncoveredTiles().size());
    }

    /**
     * Verifies that uncoverCoveredComponent throws
     * EmptyComponentPoolException when no covered components remain.
     */
    @Test
    void uncoverCoveredComponent_emptyCovered() {
        flightBoardStd.getComponentPool().setCoveredTiles(new ArrayList<>());
        assertThrows(EmptyComponentPoolException.class, () -> flightBoardStd.getComponentPool().uncoverCoveredComponent());
    }

    /**
     * Verifies that removeUncoveredComponent throws
     * InvalidIndexException for an invalid index.
     */
    @Test
    void removeUncovered_invalidId_throwsInvalidIndexException() {
        assertThrows(InvalidIndexException.class, () -> flightBoardStd.removeUncoveredComponent(-999));
    }

    /**
     * Adds a component to the uncovered pool and asserts
     * that the pool size increments by one.
     */
    @Test
    void addUncoveredTile_increasesUncovered() {
        ShipComponent comp = flightBoardStd.getComponentPool().getCoveredTiles().getFirst();
        int before = flightBoardStd.getComponentPool().getUncoveredTiles().size();
        flightBoardStd.addUncoveredTile(comp);
        assertEquals(before + 1, flightBoardStd.getComponentPool().getUncoveredTiles().size());
    }

    /**
     * Converts the board to DTO, clones it, converts back to entity,
     * and asserts that the gameDeck size remains the same.
     */
    @Test
    void toDTO_toEntity_test() {
        flightBoardStd.toDTO();
        FlightBoard clone = flightBoardStd.clone();
        clone.toEntity();
        assertEquals(flightBoardStd.getGameDeck().size(), clone.getGameDeck().size());
    }

    /**
     * clone() makes a deep copy that is independent.
     */
    @Test
    void clone_boardTest() {
        FlightBoard copy = flightBoardStd.clone();
        assertNotSame(flightBoardStd, copy);
        Game newGame = new Game();
        flightBoardStd.setGame(newGame);
        assertNotEquals(newGame, copy.getGame()); //copia e originale game diversi
    }

    /**
     * setStartingPos throws on bad index and on collision.
     */
    @Test
    void setStartingPos_throws() throws Exception {
        assertThrows(InvalidIndexException.class, () -> flightBoardStd.setStartingPos(p1, 0));
        flightBoardStd.setStartingPos(p1, 1);
        assertThrows(AlreadyTakenPositionException.class, () -> flightBoardStd.setStartingPos(p2, 1));
    }

    /**
     * addPlayerPos and getPlayerPosition must update and return correctly.
     */
    @Test
    void addPlayerPos_getPlayerPositionTest() throws Exception {
        flightBoardStd.setStartingPos(p1, 1);
        flightBoardStd.setStartingPos(p2, 2);
        flightBoardStd.addPlayerPos(p1.getNickname(), 5);
        int pos = flightBoardStd.getPlayerPosition(p1.getNickname());
        assertEquals(1, pos);
    }

    /**
     * uncoverCoveredComponent and removeUncoveredComponent handle pool correctly.
     */
    @Test
    void componentPool_uncoverAndRemove_behaviour() throws Exception {
        ShipComponent handledComp = flightBoardStd.getComponentPool().getCoveredTiles().getFirst();
        flightBoardStd.addUncoveredTile(handledComp);
        ShipComponent removed = flightBoardStd.removeUncoveredComponent(Integer.parseInt(handledComp.getId()));
        assertSame(handledComp, removed);
        flightBoardStd.getComponentPool().setCoveredTiles(new ArrayList<>());
        assertThrows(EmptyComponentPoolException.class, () -> flightBoardStd.uncoverCoveredComponent());
    }

    /**
     * getters and setters all in one test.
     */
    @Test
    void testGetterSetter_and_miscMethods() {
        assertFalse(flightBoardStd.getIsTrialRunFlightBoard());
        assertEquals(3, flightBoardStd.getTimerMaxSlots());
        assertEquals(game, flightBoardStd.getGame());
        Game game2 = new Game();
        flightBoardStd.setGame(game2);
        assertEquals(game2, flightBoardStd.getGame());
        assertNotNull(flightBoardStd.getDeckMaster());
        assertEquals(12, flightBoardStd.getStartDeckSize());
        assertNotNull(flightBoardStd.getDice());
        flightBoardStd.rollDice();
        int diceValue = flightBoardStd.getDiceValue();
        assertTrue(diceValue >= 2 && diceValue <= 12);
        assertNotNull(flightBoardStd.getFlightRoute());
        assertNotNull(flightBoardStd.getComponentPool());
        assertNotNull(flightBoardStd.getGameDeck());
        flightBoardStd.setFirstDeck(new SmallDeck());
        flightBoardStd.setSecondDeck(new SmallDeck());
        flightBoardStd.setThirdDeck(new SmallDeck());
        assertNotNull(flightBoardStd.getFirstDeck());
        assertNotNull(flightBoardStd.getSecondDeck());
        assertNotNull(flightBoardStd.getThirdDeck());
    }

    /**
     * checkDoubled should simply delegate to flightRoute.
     */
    @Test
    void checkDoubledTest() {
        assertFalse(flightBoardStd.checkDoubled(p1)); //Nessuno è doppiato all'inizio
    }

    /**
     * removeAndGetStarterCabin should throw if no cabin of that color.
     */
    @Test
    void removeAndGetStarterCabinTest() {
        ShipComponent cabin = flightBoardStd.removeAndGetStarterCabin(RocketColor.RED);
        assertNotNull(cabin);
    }

    /**
     * removePlayer should remove from flightRoute without error.
     */
    @Test
    void removePlayer_delegatesToFlightRoute() throws Exception {
        flightBoardStd.setStartingPos(p1, 1);
        flightBoardStd.removePlayer(p1.getNickname());
        assertEquals(0, flightBoardStd.getPlayerPosition(p1.getNickname()));
    }
}
