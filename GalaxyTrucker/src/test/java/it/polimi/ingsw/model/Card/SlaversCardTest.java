package it.polimi.ingsw.model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class SlaversCardTest {
    private SlaversCard slaversCard;

    @BeforeEach
    public void setUp() {
        slaversCard = new SlaversCard();
    }

    @Test
    public void testSetterGetter() {
        slaversCard.setLostDays(2);
        assertTrue(slaversCard.getLostDays().isPresent());
        assertEquals(2, slaversCard.getLostDays().get());

        slaversCard.setGainedCredits(3);
        assertTrue(slaversCard.getGainedCredits().isPresent());
        assertEquals(3, slaversCard.getGainedCredits().get());

        slaversCard.setRequiredCrewMembers(1);
        assertTrue(slaversCard.getRequiredCrewMembers().isPresent());
        assertEquals(1, slaversCard.getRequiredCrewMembers().get());

        slaversCard.setLostCrewMembers(2);
        assertTrue(slaversCard.getLostCrewMembers().isPresent());
        assertEquals(2, slaversCard.getLostCrewMembers().get());
    }

}