package it.polimi.ingsw.model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class MeteorTest {
    private Meteor meteor;

    @BeforeEach
    void setUp() {
        meteor = new Meteor();
    }

    /**
     * Test setter and getter for meteor size.
     */
    @Test
    void meteorSizeTest() {
        meteor.setMeteorSize(Size.BIG);
        assertEquals(Size.BIG, meteor.getMeteorSize());
        meteor.setMeteorSize(Size.SMALL);
        assertEquals(Size.SMALL, meteor.getMeteorSize());
    }

    /**
     * Test setter and getter for meteor direction.
     */
    @Test
    void meteorDirectionTest() {
        meteor.setMeteorDirection(Direction.RIGHT);
        assertEquals(Direction.RIGHT, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.LEFT);
        assertEquals(Direction.LEFT, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.BOTTOM);
        assertEquals(Direction.BOTTOM, meteor.getMeteorDirection());
        meteor.setMeteorDirection(Direction.TOP);
        assertEquals(Direction.TOP, meteor.getMeteorDirection());
    }

    /**
     * Test toString includes both direction and size.
     */
    @Test
    void toStringTest() {
        meteor.setMeteorDirection(Direction.TOP);
        meteor.setMeteorSize(Size.BIG);
        String toStr = meteor.toString();
        assertTrue(toStr.startsWith("Meteor:"));
        assertTrue(toStr.contains("TOP"));
        assertTrue(toStr.contains("BIG"));
    }

    /**
     * Test equals.
     */
    @Test
    void equalsTest() {
        Meteor a = new Meteor();
        a.setMeteorDirection(Direction.BOTTOM);
        a.setMeteorSize(Size.SMALL);

        Meteor b = new Meteor();
        b.setMeteorDirection(Direction.BOTTOM);
        b.setMeteorSize(Size.SMALL);

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "error");

        Meteor c = new Meteor();
        c.setMeteorDirection(Direction.TOP);
        c.setMeteorSize(Size.SMALL);
        assertNotEquals(a, c);

        Meteor d = new Meteor();
        d.setMeteorDirection(Direction.BOTTOM);
        d.setMeteorSize(Size.BIG);
        assertNotEquals(a, d);
    }
}
