package it.polimi.ingsw.model.Game;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    private Game game;
    private Player player1, player2;

    @BeforeEach
    void setUp() {
        InputCommand start = new InputCommand();
        start.setAttributes("false Player1 Player2");
        game = new Game(start);
        game.setFlightBoard(new FlightBoard(false, game));
        player1 = game.getPlayerByNickname("Player1");
        player2 = game.getPlayerByNickname("Player2");
    }

    /**
     * clone() should copy active and defeated lists.
     */
    @Test
    void clone_deepCopy_independentLists() {
        Game copy = game.clone();
        copy.getActivePlayerList().remove(player1);
        copy.getDefeatedPlayersList().add(player1);
        assertEquals(2, game.getActivePlayerListSize());
        assertTrue(game.getDefeatedPlayersList().isEmpty());
    }

    /**
     * setPlayer() replaces existing player state.
     */
    @Test
    void setPlayer_updatesPlayerInActiveList() {
        player1.addCredits(5);
        Player modified = player1.clone();
        modified.addCredits(2);
        game.setPlayer(modified);
        assertEquals(7, game.getPlayerByNickname("Player1").getCredits());
    }

    /**
     * getPlayerByNickname() returns null when name not found.
     */
    @Test
    void getPlayerByNickname_unknown_returnsNull() {
        assertNull(game.getPlayerByNickname("Player0"));
    }

    /**
     * defeatPlayer() moves from active to defeated and updates route.
     */
    @Test
    void defeatPlayer_movesToDefeatedAndRemovesFromActive() throws Exception {
        FlightRoute route = game.getFlightRoute();
        route.setStartingPos("Player1", 1);
        route.setStartingPos("Player2", 2);

        game.defeatPlayer(player1);
        assertFalse(game.getActivePlayerList().contains(player1));
        assertTrue(game.getDefeatedPlayersList().contains(player1));
        // A non deve più esserci nella flightRoute
        assertFalse(route.getPlayersOrderNicknameList().contains("Player1"));
    }

    /**
     * lossCheck() true when no humans aboard.
     */
    @Test
    void lossCheck_noHumans_returnsTrue() {
        assertTrue(game.lossCheck(player1));
    }

    /**
     * lossCheck() true when player is doubled.
     */
    @Test
    void lossCheck_doubled_returnsTrue() throws Exception {
        FlightRoute route = game.getFlightRoute();
        route.setStartingPos("Player1", 1);
        route.setStartingPos("Player2", 2);
        route.addPlayerPos("Player2", route.getMaxPos() + 1);
        assertTrue(game.lossCheck(player2));
    }

    /**
     * computeFinalScore() applies arrival order bonus.
     */
    @Test
    void computeFinalScore_arrivalOrderBonus() throws Exception {
        FlightRoute route = game.getFlightRoute();
        route.setStartingPos("Player1", 1);
        route.setStartingPos("Player2", 2);
        assertEquals(0, player1.getCredits());
        assertEquals(0, player2.getCredits());

        game.computeFinalScore();

        assertEquals(6, player1.getCredits());
        assertEquals(4, player1.getScoreBoard().getArrivalOrderBonus());
        assertTrue(player1.getScoreBoard().isWonCutestShip());
        assertEquals(5, player2.getCredits());
        assertEquals(3, player2.getScoreBoard().getArrivalOrderBonus());
        assertTrue(player1.getScoreBoard().isWonCutestShip());
    }

    /**
     * computeFinalScore() discarded components.
     */
    @Test
    void computeFinalScore_discardedComponentsPenalty() {
        ShipComponent comp = TestUtils.createShipComponent(0);
        player1.getShip().getShipDiscart().addComponent(comp);
        assertEquals(1, player1.getShip().getShipDiscart().getNumOfComponents());

        game.computeFinalScore();

        assertEquals(1, player1.getCredits());
        assertEquals(1, player1.getScoreBoard().getLostComponents());
    }

    /**
     * computeFinalScore() awards credits from selling goods.
     */
    @Test
    void computeFinalScore_remainingGoodsCredit() throws Exception {
        CargoBay cargoBay = new CargoBay(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), CargoHoldType.NORMAL, 2);
        cargoBay.setCanBePutBack(true);
        cargoBay.setIsSoldered(false);
        cargoBay.setCoordinates(new Coordinates(3, 2));
        cargoBay.addGoods(new Goods(GoodsColor.RED));
        player2.getShip().setComponentAt(new Coordinates(3, 2), cargoBay);
        game.computeFinalScore();

        assertEquals(4, player2.getCredits());
        assertEquals(4, player2.getScoreBoard().getCreditsFromSelling());
    }

    /**
     * getComponentPool() forwards to flight board.
     */
    @Test
    void getComponentPool_forwardsCorrectly() {
        assertSame(game.getFlightBoard().getComponentPool(), game.getComponentPool());
    }

    /**
     * getFlightRoute() forwards to flight board.
     */
    @Test
    void getFlightRoute_forwardsCorrectly() {
        assertSame(game.getFlightBoard().getFlightRoute(), game.getFlightRoute());
    }

    /**
     * getActivePlayerList() returns a copy, not the internal list.
     */
    @Test
    void getActivePlayerList_returnsDefensiveCopy() {
        ArrayList<Player> copy = game.getActivePlayerList();
        copy.clear();
        assertEquals(2, game.getActivePlayerList().size());
    }

    /**
     * getDefeatedPlayersList() returns a copy, not the internal list.
     */
    @Test
    void getDefeatedPlayersList_returnsDefensiveCopy() {
        ArrayList<Player> copy = game.getDefeatedPlayersList();
        copy.add(player1);
        assertTrue(game.getDefeatedPlayersList().isEmpty());
    }

    /**
     * getIsTrial() reflects the flag passed at construction.
     */
    @Test
    void getIsTrial_reflectsConstructorArgument() {
        assertFalse(game.getIsTrial());
    }

    /**
     * getGameContextBean() / setGameContextBean() store and retrieve the same bean.
     */
    @Test
    void setAndGetGameContextBean_roundTrips() {
        GameContextBean bean = game.getGameContextBean();
        bean.setCurrentTimerPosition(5);
        game.setGameContextBean(bean);
        assertEquals(5, game.getGameContextBean().getCurrentTimerPosition());
    }
}
