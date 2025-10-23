package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DiceTest {
    private Dice dice;

    @BeforeEach
    void setUp() {
        dice = new Dice();
    }

    /**
     * Default constructor should initialize both dice to value = 1,
     * so the sum is 2 and toString() returns "2".
     */
    @Test
    void constructorDiceTest() {
        assertEquals(2, dice.getCurrValue());
        assertEquals("2", dice.toString());
    }

    /**
     * rollDice() should produce a sum between 2 and 12 inclusive.
     */
    @RepeatedTest(10)
    void rollDice() {
        dice.rollDice();
        int sum = dice.getCurrValue();
        assertTrue(sum >= 2 && sum <= 12);
    }

    /**
     * toString() must always match the numeric sum of the two dice.
     */
    @Test
    void matchesCurrentValue() {
        dice.rollDice();
        String sum = Integer.toString(dice.getCurrValue());
        assertEquals(sum, dice.toString());
    }


    /**
     * clone() must produce a deep copy: same sum but distinct objects.
     */
    @Test
    void cloneTest() {
        dice.rollDice();
        int originalSum = dice.getCurrValue();
        Dice clone = dice.clone();
        assertNotSame(dice, clone);
        assertEquals(originalSum, clone.getCurrValue());
    }
}
