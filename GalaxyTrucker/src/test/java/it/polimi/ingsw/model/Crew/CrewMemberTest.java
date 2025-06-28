package it.polimi.ingsw.model.Crew;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CrewMemberTest {
    CrewMember crewMember = new CrewMember();

    @Test
    public void testCrewMember() {
        assertFalse(crewMember.isAlien());
    }
}
