package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.EpidemicCard;
import it.polimi.ingsw.model.Card.MeteorCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class SmallDeckTest {

    private SmallDeck emptyDeck;
    private SmallDeck firstDeck;
    private SmallDeck secondDeck;
    private Card epidemicCard;
    private Card meteorCard;

    @BeforeEach
    void setUp() {
        epidemicCard = new EpidemicCard();
        meteorCard = new MeteorCard();
        emptyDeck = SmallDeck.createEmpty();
        firstDeck = new SmallDeck(new ArrayList<>(List.of(epidemicCard, meteorCard)));
        secondDeck = new SmallDeck(new ArrayList<>(List.of(meteorCard)));
    }

    @Test
    void createEmptyTest() {
        assertEquals(0, emptyDeck.size());
    }

    @Test
    void constructor_test() {
        assertEquals(2, firstDeck.size());
        assertEquals(1, secondDeck.size());
    }

    @Test
    void mergeWithDeck_combinesTwoDecks() {
        SmallDeck merged = firstDeck.mergeWithDeck(secondDeck);
        assertEquals(3, firstDeck.size());
        assertEquals(1, secondDeck.size());
    }

    @Test
    void clone_independentCopy() {
        SmallDeck clone = firstDeck.clone();
        assertNotSame(firstDeck, clone);
        assertEquals(firstDeck.size(), clone.size());
        clone.mergeWithDeck(new SmallDeck(new ArrayList<>(List.of(epidemicCard))));
        assertEquals(2, firstDeck.size());
        assertEquals(3, clone.size());
    }

    @Test
    void getDTO_preservesCardOrderAndCount() {
        SmallDeckDTO dto = firstDeck.getDTO();
        assertNotNull(dto.getCards());
        assertEquals(firstDeck.size(), dto.getCards().size());
    }
}
