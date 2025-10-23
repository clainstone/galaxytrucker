package it.polimi.ingsw.model.Crew;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class CrewMemberTest {
    CrewMember crewMember = new CrewMember();

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Test CrewMember that is not flagged as an Alien.
     */
    @Test
    public void testCrewMember() {
        assertFalse(crewMember.isAlien());
    }
}
