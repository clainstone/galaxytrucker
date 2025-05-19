package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Crew.*;
import it.polimi.ingsw.model.Ship.ShipGrid;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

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
    }

    @Test
    public void isStarterAndLoadTypeTest() {
        assertTrue(cabin.getIsStarter());
        assertEquals(LoadType.HUMAN, cabin.getLoadType());
    }

    @Test
    public void addRemoveCrewMemberTest() throws CollectionSizeLimitExceeded, NotFoundException {
        CrewMember crewMember1 = new CrewMember();
        CrewMember crewMember2 = new CrewMember();

        cabin.addCrewMember(crewMember1);
        assertEquals(1, cabin.getCrewMembers().size());

        cabin.addCrewMember(crewMember2);
        assertEquals(2, cabin.getCrewMembers().size());
        assertThrows(CollectionSizeLimitExceeded.class, () -> cabin.addCrewMember(new CrewMember()));

        cabin.removeCrewMember();
        cabin.removeCrewMember();
        assertThrows(NotFoundException.class, () -> cabin.removeCrewMember());
    }

    @Test
    public void addAlienTest() throws CollectionSizeLimitExceeded, NotFoundException {
        cabin.addCrewMember(new Alien(AlienColor.BROWN));
        assertTrue(cabin.isFull());
        assertThrows(CollectionSizeLimitExceeded.class, () -> cabin.addCrewMember(new Alien(AlienColor.BROWN)));
    }

    @Test
    public void isFullIsEmptyTest() throws CollectionSizeLimitExceeded, NotFoundException {
        assertFalse(cabin.isFull());
        assertTrue(cabin.isEmpty());
        assertEquals(0, cabin.getNumOfHumans());

        cabin.addCrewMember(new CrewMember());
        assertFalse(cabin.isFull());
        assertEquals(1, cabin.getNumOfHumans());

        cabin.addCrewMember(new CrewMember());
        assertTrue(cabin.isFull());
        assertEquals(2, cabin.getNumOfHumans());
    }

    @Test
    public void testHabitabilityDisconnect() throws NoSuchElementException {
        AlienModule wrongModule = new AlienModule(
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                AlienColor.PURPLE);
        assertThrows(NoSuchElementException.class, () -> cabin.disconnectAlienModule(wrongModule));
    }
}
