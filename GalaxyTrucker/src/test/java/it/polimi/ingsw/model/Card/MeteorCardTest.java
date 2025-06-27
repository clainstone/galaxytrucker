package it.polimi.ingsw.model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * @author Giosia Pacilli
 */

public class MeteorCardTest {
    private MeteorCard meteorCard;

    @BeforeEach
    void setUp() {
        meteorCard = new MeteorCard();
    }

    @Test
    void meteorCardTest() {
        ArrayList<Meteor> meteors = new ArrayList<>();

        meteors.add(new Meteor());
        meteors.add(new Meteor());
        meteors.add(new Meteor());
        meteors.add(new Meteor());

        meteorCard.setMeteorsList(meteors);
        assertFalse(meteorCard.getMeteorsList().isEmpty());
        assertEquals(4, meteorCard.getNumOfMeteors());
        assertEquals(meteors, meteorCard.getMeteorsList());
    }

}
