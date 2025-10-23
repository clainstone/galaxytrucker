package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.Player.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class CabinTest {
    Cabin cabin;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        Cabin covCabin = new Cabin();
    }

    /**
     * Test that starter flag is true and load type is HUMAN.
     */
    @Test
    void isStarterAndLoadTypeTest() {
        assertTrue(cabin.getIsStarter());
        assertEquals(LoadType.HUMAN, cabin.getLoadType());
        cabin.setStarterColor(RocketColor.RED);
        assertEquals(RocketColor.RED, cabin.getStarterColor());
    }

    /**
     * Test adding and removing human crew members.
     */
    @Test
    void addRemoveCrewMemberTest() throws Exception {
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

    /**
     * Test adding an alien fills the cabin.
     */
    @Test
    void addAlienTest() throws Exception {
        cabin.addCrewMember(new Alien(AlienColor.BROWN));
        assertTrue(cabin.isFull());
        assertThrows(CollectionSizeLimitExceeded.class, () -> cabin.addCrewMember(new Alien(AlienColor.BROWN)));
    }

    /**
     * Test isFull, isEmpty.
     */
    @Test
    void isFullIsEmptyTest() throws Exception {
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

    /**
     * Test fullFill populates cabin with two human crew members.
     */
    @Test
    void testFullFill() {
        cabin.fullFill();
        assertFalse(cabin.isEmpty());
        assertEquals(2, cabin.getCrewMembers().size());
        assertFalse(cabin.getCrewMembers().getFirst().isAlien());
    }

    /**
     * Test clone.
     */
    @Test
    void testClone() throws Exception {
        cabin.addCrewMember(new CrewMember());
        Cabin copy = cabin.clone();
        assertNotSame(cabin, copy);
        assertEquals(cabin.getIsStarter(), copy.getIsStarter());
        assertEquals(cabin.getCrewMembers().size(), copy.getCrewMembers().size());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        cabin.accept(visitor);
        verify(visitor).visit(cabin);
    }
}
