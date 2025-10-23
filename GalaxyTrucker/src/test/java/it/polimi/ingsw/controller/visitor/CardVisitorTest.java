package it.polimi.ingsw.controller.visitor;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CardVisitorTest {
    private Game game;
    private GameController controller;
    private TurnHandlerContainer container;
    private CardVisitor visitor;
    private Player player1, player2;

    @BeforeEach
    void setUp() {
        player1 = TestUtils.createPlayer("player1");
        player1.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("player2");
        player2.setPlayerIsOnline(true);
        game = TestUtils.createGame(List.of(player1, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));

        controller = TestUtils.createFakeGameController(game);
        container = new TurnHandlerContainer(controller);
        visitor = new CardVisitor(game, controller);
    }

    /**
     * AbandonedShipCard visitor Test
     */
    @Test
    void visit_AbandonedShipCardTest() {
        visitor.visit(new AbandonedShipCard());
        assertNotNull(container.getClass());
    }

    /**
     * AbandonedStationCard visitor Test
     */
    @Test
    void visit_AbandonedStationCardTest() {
        visitor.visit(new AbandonedStationCard());
        assertNotNull(container.getClass());
    }

    /**
     * CombatZoneCard visitor Test
     */
    @Test
    void visit_CombatZoneCardTest() {
        visitor.visit(new CombatZoneCard());
        assertNotNull(container.getClass());
    }

    /**
     * EpidemicCard visitor Test
     */
    @Test
    void visit_EpidemicCardTest() {
        visitor.visit(new EpidemicCard());
        assertNotNull(container.getClass());
    }

    /**
     * MeteorCard visitor Test
     */
    @Test
    void visit_MeteorCardTest() {
        visitor.visit(new MeteorCard());
        assertNotNull(container.getClass());
    }

    /**
     * OpenSpaceCard visitor Test
     */
    @Test
    void visit_OpenSpaceCardTest() {
        visitor.visit(new OpenSpaceCard());
        assertNotNull(container.getClass());
    }

    /**
     * PiratesCard visitor Test
     */
    @Test
    void visit_PiratesCardTest() {
        visitor.visit(new PiratesCard());
        assertNotNull(container.getClass());
    }

    /**
     * PlanetCard visitor Test
     */
    @Test
    void visit_PlanetCardTest() {
        visitor.visit(new PlanetCard());
        assertNotNull(container.getClass());
    }

    /**
     * SlaversCard visitor Test
     */
    @Test
    void visit_SlaversCardTest() {
        visitor.visit(new SlaversCard());
        assertNotNull(container.getClass());
    }

    /**
     * SmugglersCard visitor Test
     */
    @Test
    void visit_SmugglersCardTest() {
        visitor.visit(new SmugglersCard());
        assertNotNull(container.getClass());
    }

    /**
     * StardustCard visitor Test
     */
    @Test
    void visit_StardustCardTest() {
        visitor.visit(new StardustCard());
        assertNotNull(container.getClass());
    }

    /**
     * SabotageCard visitor Test
     */
    @Test
    void visit_SabotageCardTest() {
        visitor.visit(new SabotageCard());
        assertNotNull(container.getClass());
    }
}
