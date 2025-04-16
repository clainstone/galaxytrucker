package it.polimi.ingsw.model.board;

import org.junit.jupiter.api.Test;

public class TimerTest {
    @Test
    public void Test() throws InterruptedException {
        CustomTimer customTimer = new CustomTimer(null, 2000);
        customTimer.start();
        Thread.sleep(10000);

    }
}
