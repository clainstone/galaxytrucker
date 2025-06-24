package it.polimi.ingsw.controller.playerController.playerstate.bulding;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.ShipPopulatingState;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.Side;
import it.polimi.ingsw.model.components.SideType;
import it.polimi.ingsw.utilsTest.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShipPopulatingStateTest {

    private Game game;
    private Player player;
    private Player player2;
    private GameController controller;
    private PlayerFiniteStateMachine fsm;
    private PlayerFiniteStateMachine fsm2;
    private ShipPopulatingState state;
    private ShipPopulatingState state2;

    @BeforeEach
    public void setUp() throws Exception {
        player = TestUtils.createPlayer("Player1");
        player.setPlayerIsOnline(true);
        player2 = TestUtils.createPlayer("Player2");
        player2.setPlayerIsOnline(false);
        game = TestUtils.createGame(List.of(player, player2), List.of(RocketColor.RED, RocketColor.BLUE));
        game.setFlightBoard(new FlightBoard(false, game));

        Ship validShip = TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json");
        player.setShip(validShip);
        player2.setShip(TestUtils.loadShipFromJson("shipGrid/valid_ship/valid_ship.json"));
        for (Player p : List.of(player, player2)) {
            for (Cabin c : p.getShip().getCabins()) {
                c.addCrewMember(new CrewMember());
                c.removeCrewMember();
            }
        }

        controller = TestUtils.createFakeGameController(game);
        fsm = spy(new PlayerFiniteStateMachine(player, game, controller));
        fsm2 = spy(new PlayerFiniteStateMachine(player2, game, controller));
        state = new ShipPopulatingState(game, fsm, PlayerStateName.POPULATING_SHIP);
        state2 = new ShipPopulatingState(game, fsm2, PlayerStateName.POPULATING_SHIP);
        fsm.setCurrentState(state);
        fsm2.setCurrentState(state2);
    }

    @Test
    void addHuman_validCoordinates_addsHumanNoTransition() throws Exception {
        Coordinates internal = new Coordinates(1, 2);
        Cabin cabin = (Cabin) game.getShipByPlayer(player).getComponentAt(internal);
        assertNotNull(cabin);
        assertFalse(cabin.isFull());

        InputCommand cmd = TestUtils.createInputCommand(CommandName.HUM, "5", "7");
        state.acceptMessage(cmd);
        state.acceptMessage(cmd);

        Cabin cabinAfter = (Cabin) game.getShipByPlayer(player).getComponentAt(internal);
        assertTrue(cabinAfter.isFull());
        verify(fsm, never()).transition(any());
    }

    @Test
    void addHuman_nonNumericInput_errorNoTransition() throws Exception {
        Coordinates coord = new Coordinates(1, 2);
        Cabin cabin = (Cabin) game.getShipByPlayer(player).getComponentAt(coord);
        assertNotNull(cabin);
        assertFalse(cabin.isFull());

        InputCommand cmd = TestUtils.createInputCommand(CommandName.HUM, "error1", "error2");
        state.acceptMessage(cmd);

        Cabin cabinAfter = (Cabin) game.getShipByPlayer(player).getComponentAt(coord);
        assertFalse(cabinAfter.isFull(), "Cabin should remain empty after invalid input");
        verify(fsm, never()).transition(any());
    }

    @Test
    void addHuman_outOfBounds_errorNoTransition() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.HUM, "3", "7");
        state.acceptMessage(cmd);

        Coordinates internal = new Coordinates(1, 2);
        Cabin cabinAfter = (Cabin) game.getShipByPlayer(player).getComponentAt(internal);
        assertFalse(cabinAfter.isFull());
        verify(fsm, never()).transition(any());
    }

    @Test
    void addHuman_alreadyPresent_errorNoTransition() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.HUM, "5", "7");
        state.acceptMessage(cmd);
        state.acceptMessage(cmd);

        Cabin cabin = (Cabin) game.getShipByPlayer(player).getComponentAt(new Coordinates(1, 2));
        assertTrue(cabin.isFull());

        state.acceptMessage(cmd);
        Cabin cabinAfter = (Cabin) game.getShipByPlayer(player).getComponentAt(new Coordinates(1, 2));
        assertTrue(cabinAfter.isFull(), "Cabina deve rimanere piena dopo tentativo extra");
        verify(fsm, never()).transition(any());
    }

    @Test
    void addAlien_purpleValid_addsPurpleAlienNoTransition() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.AL, "5", "7", "p");
        state.acceptMessage(cmd);

        Coordinates internal = new Coordinates(1, 2);
        Cabin cabin = (Cabin) game.getShipByPlayer(player).getComponentAt(internal);
        assertFalse(cabin.isEmpty());
        assertTrue(cabin.getCrewMembers().getFirst().isAlien());
        assertEquals(AlienColor.PURPLE, ((Alien) cabin.getCrewMembers().getFirst()).getColor());
        verify(fsm, never()).transition(any());
    }

    @Test
    void addAlien_purpleTwice_errorNoTransition() throws Exception {
        InputCommand cmd = TestUtils.createInputCommand(CommandName.AL, "5", "7", "p");
        state.acceptMessage(cmd);

        Cabin cabin = (Cabin) game.getShipByPlayer(player).getComponentAt(new Coordinates(1, 2));
        assertFalse(cabin.isEmpty());
        assertTrue(cabin.getCrewMembers().getFirst().isAlien());
        assertEquals(AlienColor.PURPLE, ((Alien) cabin.getCrewMembers().getFirst()).getColor());

        state.acceptMessage(cmd);
        Cabin cabinAfter = (Cabin) game.getShipByPlayer(player).getComponentAt(new Coordinates(1, 2));
        assertFalse(cabinAfter.isEmpty());
        assertEquals(1, cabinAfter.getCrewMembers().size());
        verify(fsm, never()).transition(any());
    }

    @Test
    void addAlien_brownValid_addsBrownAlienNoTransition() throws Exception {
        Ship ship = game.getShipByPlayer(player);
        Coordinates coordCabin = new Coordinates(3, 2);
        Cabin testCabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR), false);
        testCabin.setCoordinates(coordCabin);
        game.getShipByPlayer(player).removeComponentAt(coordCabin);
        ship.setComponentAt(coordCabin, testCabin);
        assertTrue(((Cabin) ship.getComponentAt(coordCabin)).isEmpty());

        InputCommand cmd = TestUtils.createInputCommand(CommandName.AL, "7", "7", "b");
        state.acceptMessage(cmd);

        Cabin cabinAfter = (Cabin) ship.getComponentAt(coordCabin);
        assertFalse(cabinAfter.isEmpty(), "La cabina non deve più essere vuota");
        assertTrue(cabinAfter.getCrewMembers().getFirst().isAlien(), "Deve esserci un alieno");
        assertEquals(AlienColor.BROWN, ((Alien) cabinAfter.getCrewMembers().getFirst()).getColor());
        verify(fsm, never()).transition(any());
    }

    @Test
    void addAlien_invalidColor_errorNoTransition() {
        // AL x y "x" → sendErrorMessage("Invalid alien color")
    }

    @Test
    void stop_notEnoughHumans_errorNoTransition() {
        // ST con cabine non piene → sendErrorMessage("Not enough humans")
    }

    @Test
    void stop_allCabinsFilled_transitionsToNextState() {
        // prima popola tutte le cabine con umani, poi ST → transition(PlayerStateName.<NEXT>)
    }

    @Test
    void saveShip_customMode_savesAndTransitions() {
        // abilita custom mode, SAVE filename → verify(ShipDAO.saveShip) + transition
    }

    @Test
    void automaticAction_offline_fillsHumansFillsBatteriesAndTransitions() {
        // player offline → nel costruttore automaticAction():
        //   populateShipWithHumans, fillBatteries, transition(PlayerStateName.<NEXT>)
    }
}
