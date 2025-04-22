package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.StillRunningTimerException;
import org.junit.jupiter.api.Test;

//da correggere
public class TimerTest {
    @Test
    public void Test() throws InterruptedException {
        CustomTimer customTimer = new CustomTimer(null, 2000);
        try {
            customTimer.start();
        } catch (StillRunningTimerException e) {
            throw new RuntimeException(e);
        }
        Thread.sleep(10000);

    }
}
