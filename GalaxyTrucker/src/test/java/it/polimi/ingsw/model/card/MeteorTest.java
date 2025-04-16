package it.polimi.ingsw.model.card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class MeteorTest {
    private Meteor meteor;

    @BeforeEach
    public void setUp() {
        meteor = new Meteor();
    }

    @Test
    public void meteorSizeTest() {
        meteor.setMeteorSize(Size.BIG);
        assertEquals(Size.BIG, meteor.getMeteorSize());
        meteor.setMeteorSize(Size.SMALL);
        assertEquals(Size.SMALL, meteor.getMeteorSize());
    }

    @Test
    public void meteorDirectionTest() {
        meteor.setMeteorDirection(Direction.RIGHT);
        assertEquals(Direction.RIGHT, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.LEFT);
        assertEquals(Direction.LEFT, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.BOTTOM);
        assertEquals(Direction.BOTTOM, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.TOP);
        assertEquals(Direction.TOP, meteor.getMeteorDirection());
    }
}
