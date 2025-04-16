package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class MeteorCardTest {
    private MeteorCard meteorCard;

    @BeforeEach
    public void setUp() {
        meteorCard = new MeteorCard();
    }

    @Test
    public void meteorCardTest(){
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
