package it.polimi.ingsw.model.Board;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class DiceTest {
    private Dice dice;

    @BeforeEach
    void setUp() {
        dice = new Dice();
    }

    @Test
    void initialState_() {
        assertEquals(2, dice.getCurrValue());
        assertEquals("2", dice.toString());
    }

    @RepeatedTest(10)
    void rollDice() {
        dice.rollDice();
        int sum = dice.getCurrValue();
        assertTrue(sum >= 2 && sum <= 12);
    }

    @Test
    void matchesCurrentValue() {
        ConcreteDice d1 = dice.getFirstDice();
        ConcreteDice d2 = dice.getSecondDice();
        dice.rollDice();
        String s = Integer.toString(dice.getCurrValue());
        assertEquals(s, dice.toString());
    }

    @Test
    void cloneTest() {
        dice.rollDice();
        int originalSum = dice.getCurrValue();

        Dice clone = dice.clone();
        assertNotSame(dice, clone);
        assertEquals(originalSum, clone.getCurrValue());
    }

}
