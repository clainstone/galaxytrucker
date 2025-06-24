package it.polimi.ingsw.controller;

import it.polimi.ingsw.controller.CustomTimer;
import it.polimi.ingsw.exceptions.ExpiredTimerException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//da correggere
public class CustomTimerTest {
    CustomTimer timer;
    Runnable stupiCallback = ()-> System.out.println("Timer ended");


    @BeforeEach
    public void setUp() {
        timer = new CustomTimer(null, 1000, stupiCallback );
    }

    /*
    @Test
    public void testStartAndStop() throws StillRunningTimerException {
        assertDoesNotThrow(() -> timer.start());
        try {
            timer.stop();
        } catch (ExpiredTimerException e) {
            throw new RuntimeException(e);
        }
    }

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

    @Test
    public void testTimerExpired() throws Exception {
        timer.start();
        Thread.sleep(1100);
    }
    */

    //Da testare callBack, attesa approvazione di Mockito

}
