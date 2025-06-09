package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.client.tui.PrintVisitor;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AttributeCardsTest {

    public static class FakeClass extends AttributeCards{

        @Override
        public void accept(CardVisitor visitor) {
            //Non serve
        }

        @Override
        public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {

        }

        @Override
        public void accept(PrintVisitor printVisitor) {

        }

        @Override
        public CardDTO getDTO(){
            return null;
        }
    }

    AttributeCards attributeCards = new FakeClass();

    @Test
    public void testGetSet() {
        attributeCards.setLostDays(1);
        attributeCards.setGainedCredits(2);
        attributeCards.setLostCrewMembers(3);
        attributeCards.setRequiredCannonStrength(4);
        attributeCards.setRequiredCrewMembers(5);
        attributeCards.setLostGoods(6);
        assertEquals(Optional.of(1), attributeCards.getLostDays());
        assertEquals(Optional.of(2), attributeCards.getGainedCredits());
        assertEquals(Optional.of(3), attributeCards.getLostCrewMembers());
        assertEquals(Optional.of(4), attributeCards.getRequiredCannonStrength());
        assertEquals(Optional.of(5), attributeCards.getRequiredCrewMembers());
        assertEquals(Optional.of(6), attributeCards.getLostGoods());
    }
}
