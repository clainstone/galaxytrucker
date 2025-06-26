package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class ConcreteDiceTest {

    @Test
    void defaultConstructor_setsValue1() {
        ConcreteDice dice = new ConcreteDice();
        assertEquals(1, dice.getValue());
    }

    @RepeatedTest(10)
    void roll_neverGoesOutside1to6() {
        ConcreteDice dice = new ConcreteDice();
        dice.roll();
        int value = dice.getValue();
        assertTrue(value >= 1 && value <= 6);
    }

    @Test
    void clone_preservesValue() {
        ConcreteDice dice1 = new ConcreteDice();
        dice1.roll();
        int original = dice1.getValue();

        ConcreteDice dice2 = dice1.clone();
        assertNotSame(dice1, dice2);
        assertEquals(original, dice2.getValue());
    }
}
