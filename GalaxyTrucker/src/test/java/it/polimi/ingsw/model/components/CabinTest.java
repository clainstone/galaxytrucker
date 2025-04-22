package it.polimi.ingsw.model.Components;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.BusyCoordinatesException;
import it.polimi.ingsw.exceptions.CrewMembersLimitExceeded;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Crew.*;
import it.polimi.ingsw.model.Ship.ShipGrid;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedList;
import java.util.NoSuchElementException;

public class CabinTest {
    Cabin cabin;

    @BeforeEach
    public void setUp(){
        cabin = new Cabin(
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                true);
        assertEquals(LoadType.HUMAN, cabin.getLoadType());
    }

    @Test
    public void testConnectToNearByModules() throws InvalidIndexException, BusyCoordinatesException {
        ShipGrid shipGrid = new ShipGrid();
        Cabin cabin = new Cabin(
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                true
        );

        AlienModule north = new AlienModule(new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR), AlienColor.BROWN);
        AlienModule south = new AlienModule(new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR), AlienColor.BROWN);
        AlienModule east = new AlienModule(new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR),new Side(SideType.UNIVERSAL_CONNECTOR), AlienColor.BROWN);

        shipGrid.setComponentAt(new Coordinates(2,2), cabin);
        shipGrid.setComponentAt(new Coordinates(1,2), north);
        shipGrid.setComponentAt(new Coordinates(3,2), south);
        shipGrid.setComponentAt(new Coordinates(2,3), east);

        cabin.connectToNearbyModules(shipGrid);

        assertEquals(3, cabin.getModules().size());
        assertTrue(cabin.getModules().contains(north));
        assertTrue(cabin.getModules().contains(south));
        assertTrue(cabin.getModules().contains(east));

        assertTrue(north.getConnectedCabins().contains(cabin));
        assertTrue(south.getConnectedCabins().contains(cabin));
        assertTrue(east.getConnectedCabins().contains(cabin));
    }

    @Test
    public void testConnectAlienModule() throws AlreadyPresentException {
        AlienModule alienModule = new AlienModule(
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.SINGLE_CONNECTOR),
                AlienColor.BROWN);
        cabin.connectAlienModule(alienModule);
        assertTrue(cabin.getModules().contains(alienModule));

        assertThrows(AlreadyPresentException.class, () -> cabin.connectAlienModule(alienModule));
    }

    @Test
    public void testRemoveCrewMember() {
        CrewMember crewMember = new CrewMember();
        cabin.addCrewMember(crewMember);
        assertTrue(cabin.getCrewMembers().contains(crewMember));
        assertEquals(crewMember, cabin.getCrewMembers().getFirst());
        assertEquals(1, cabin.getCrewMembers().size());
        cabin.removeCrewMember();
        assertFalse(cabin.getCrewMembers().contains(new CrewMember()));
        assertThrows(NoSuchElementException.class, () -> cabin.removeCrewMember());
    }

    @Test
    public void testDisconnectAlienModule() {
        AlienModule alienModule = new AlienModule(
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.SINGLE_CONNECTOR),
                AlienColor.BROWN);

        cabin.connectAlienModule(alienModule);
        cabin.addCrewMember(new Alien(AlienColor.BROWN));
        cabin.disconnectAlienModule(alienModule);
        assertEquals(0, cabin.getCrewMembers().size());
    }

    @Test
    public void testRemoveFromModules(){
        AlienModule alienModule = new AlienModule(
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.SINGLE_CONNECTOR),
                AlienColor.BROWN);
        alienModule.connectCabin(cabin);
        cabin.connectAlienModule(alienModule);
        cabin.removeFromModules();
        assertFalse(alienModule.getConnectedCabins().contains(cabin));

    }
}
