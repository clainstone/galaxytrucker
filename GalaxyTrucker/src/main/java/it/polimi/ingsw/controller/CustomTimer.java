package it.polimi.ingsw.controller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.ExpiredTimerException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.utils.MyLock;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Represents the game timer used in level two games during the building phase.
 *
 * @author alessandro
 */
@JsonIgnoreProperties(value = {"flightBoard"})
public class CustomTimer {
    private final int maxTime;
    private final MyLock mylock = new MyLock();
    Task task;
    /**
     * it represents the Time since the timer has been started
     */
    private long startTime;
    private Timer timer;
    private GameController gameController;
    private volatile Boolean isRunning;
    private Runnable callBack;

/*================================CONSTRUCTORS AREA==================================*/
    public CustomTimer(GameController gameController, int maxTime, Runnable callBack) {
        this.gameController = gameController;
        this.maxTime = maxTime;
        isRunning = false;
        this.callBack = callBack;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Starts a new timer of {@code maxTime} milliseconds. Submit the task to an internal {@link Timer} object.
     *
     * @throws StillRunningTimerException if the timer is still running and someone attempts to call this function
     */
    public void start() throws StillRunningTimerException {
        synchronized (mylock) {
            if (isRunning) throw new StillRunningTimerException("Timer is still running you can't start it again");
            isRunning = true;
            startTime = System.currentTimeMillis();
            task = new Task();
            timer = new Timer(true);
            timer.scheduleAtFixedRate(task, 0, 1000);
        }
    }

    /**
     * Stops the timer and cancels the internal {@link Timer} object.
     *
     * @throws ExpiredTimerException if the timer is already expired.
     */
    public void stop() throws ExpiredTimerException {
        synchronized (mylock) {
            if (isRunning) {
                isRunning = false;
                timer.cancel();
            } else throw new ExpiredTimerException("Timer expired");
        }
    }

    /**
     * This inner class represents a task that periodically checks if a specified time limit has expired.
     */
    private class Task extends TimerTask {
/*================================OVERRIDDEN METHODS AREA==================================*/
        @Override
        public void run() {
            boolean toBeKilled = false;
            boolean expired = System.currentTimeMillis() - startTime > maxTime;
            if (expired) {
                synchronized (mylock) {
                    if (isRunning) {
                        isRunning = false;
                        toBeKilled = true;
                        callBack.run();
                    }
                }
            }
            if (toBeKilled) {
                timer.cancel();
            }
        }
    }


}


