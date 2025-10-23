package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ConcreteDiceTest {

    /**
     * Verifies that a freshly created dice always starts with value 1.
     */
    @Test
    void defaultConstructorTest() {
        ConcreteDice dice = new ConcreteDice();
        assertEquals(1, dice.getValue());
    }

    /**
     * Ensures roll() never yields a number outside the 1–6 range.
     * Repeat it a few times just to be sure.
     */
    @RepeatedTest(10)
    void roll_neverGoesOutside1to6() {
        ConcreteDice dice = new ConcreteDice();
        dice.roll();
        int value = dice.getValue();
        assertTrue(value >= 1 && value <= 6); //il valore non esce tra 1 e 6
    }

    /**
     * Checks that clone() produces a distinct object
     * but preserves the current face value.
     */
    @Test
    void clone_preservesValue() {
        ConcreteDice dice1 = new ConcreteDice();
        dice1.roll();
        int original = dice1.getValue();

        ConcreteDice dice2 = dice1.clone();
        assertNotSame(dice1, dice2); //Controlla che siano diversi
        assertEquals(original, dice2.getValue()); //Controlla che il valore sia uguale
    }
}
