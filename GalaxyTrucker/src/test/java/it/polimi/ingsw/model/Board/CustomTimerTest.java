package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.controller.CustomTimer;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//da correggere
public class CustomTimerTest {
    CustomTimer timer;

    @BeforeEach
    public void setUp() {
        timer = new CustomTimer(null, 1000);
    }

    @Test
    public void testStartAndStop() throws StillRunningTimerException {
        assertDoesNotThrow(() -> timer.start());
        timer.stop();
    }

    @Test
    public void testStartTwice() throws StillRunningTimerException {
        timer.start();
        timer.stop();
        assertDoesNotThrow(() -> timer.start());
        timer.stop();
    }

    @Test
    public void testTimerExpired() throws Exception {
        timer.start();
        Thread.sleep(1100);
    }

    //Da testare callBack, attesa approvazione di Mockito

}
