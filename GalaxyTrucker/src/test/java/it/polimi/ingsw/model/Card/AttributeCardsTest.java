package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.dto.dto.Card.AbandonedStationCardDTO;
import it.polimi.ingsw.dto.dto.Card.AttributeCardsDTO;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AttributeCardsTest {

    AttributeCards card = new AbandonedStationCard();

    /**
     * Test basic setters and getters.
     */
    @Test
    void testGetSet() {
        card.setLostDays(1);
        card.setGainedCredits(2);
        card.setLostCrewMembers(3);
        card.setRequiredCannonStrength(4);
        card.setRequiredCrewMembers(5);
        card.setLostGoods(6);

        assertEquals(Optional.of(1), card.getLostDays());
        assertEquals(Optional.of(2), card.getGainedCredits());
        assertEquals(Optional.of(3), card.getLostCrewMembers());
        assertEquals(Optional.of(4), card.getRequiredCannonStrength());
        assertEquals(Optional.of(5), card.getRequiredCrewMembers());
        assertEquals(Optional.of(6), card.getLostGoods());
    }

    /**
     * toString testing.
     */
    @Test
    void toStringTest() {
        card.setLostDays(1);
        card.setGainedCredits(2);
        card.setLostCrewMembers(3);
        card.setRequiredCannonStrength(4);
        card.setRequiredCrewMembers(5);
        card.setLostGoods(6);

        String toStr = card.toString();
        assertTrue(toStr.contains("lostDays=Optional[1]"));
        assertTrue(toStr.contains("gainedCredits=Optional[2]"));
        assertTrue(toStr.contains("lostCrewMembers=Optional[3]"));
        assertTrue(toStr.contains("requiredCannonStrength=Optional[4]"));
        assertTrue(toStr.contains("requireCrewMembers=Optional[5]"));
        assertTrue(toStr.contains("lostGoods=Optional[6]"));
    }

    /**
     * populateDTO should copy all attributes into the DTO.
     */
    @Test
    void populateDTOTest() {
        card.setLostDays(1);
        card.setGainedCredits(2);
        card.setLostCrewMembers(3);
        card.setRequiredCannonStrength(4);
        card.setRequiredCrewMembers(5);
        card.setLostGoods(6);

        AttributeCardsDTO dto = new AbandonedStationCardDTO();
        card.populateDTO(dto);

        assertEquals(1, dto.getLostDays());
        assertEquals(2, dto.getGainedCredits());
        assertEquals(3, dto.getLostCrewMembers());
        assertEquals(4, dto.getRequiredCannonStrength());
        assertEquals(5, dto.getRequiredCrewMembers());
        assertEquals(6, dto.getLostGoods());
    }
}
