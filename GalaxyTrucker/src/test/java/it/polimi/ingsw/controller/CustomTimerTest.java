package it.polimi.ingsw.controller;

import it.polimi.ingsw.exceptions.ExpiredTimerException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class CustomTimerTest {
    CustomTimer timer;
    Runnable stupiCallback = () -> System.out.println("Timer ended");


/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        timer = new CustomTimer(null, 1000, stupiCallback);
    }

    /**
     * Test that calling start and then stop on a fresh timer
     * does not throw any exception.
     */
    @Test
    public void testStartAndStop() throws StillRunningTimerException {
        assertDoesNotThrow(() -> timer.start());
        try {
            timer.stop();
        } catch (ExpiredTimerException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Test that you can start and stop the timer twice in succession
     * without any errors, i.e. after stopping you can restart it.
     */
    @Test
    public void testStartTwice() throws StillRunningTimerException {
        timer.start();
        try {
            timer.stop();
        } catch (ExpiredTimerException e) {
            throw new RuntimeException(e);
        }
        assertDoesNotThrow(() -> timer.start());
        try {
            timer.stop();
        } catch (ExpiredTimerException e) {
            throw new RuntimeException(e);
        }
    }
}
