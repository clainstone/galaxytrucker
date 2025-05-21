package it.polimi.ingsw.controller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.controller.turnHandler.TurnHandler;
import it.polimi.ingsw.controller.turnHandler.TurnHandlerContainer;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.controller.visitor.TimerVisitor;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Represents the game timer used in level two games during the building phase.
 *
 * @author alessandro
 */
@JsonIgnoreProperties(value = {"flightBoard"})
public class CustomTimer {
    /**
     * it represents the Time since the timer has been started
     */
    private long startTime;
    private Timer timer;
    private GameController gameController;
    private final ReentrantLock lock;
    private volatile Boolean isRunning;
    private final int maxTime;
    Task task;

    public CustomTimer(GameController gameController, int maxTime) {
        this.gameController = gameController;
        this.maxTime = maxTime;
        lock = new ReentrantLock();
        isRunning = false;
    }

    /**
     * Starts a new timer of {@code maxTime} milliseconds. Submit the task to an internal {@link Timer} object.
     * @throws StillRunningTimerException if the timer is still running and someone attempts to call this function
     */
    public synchronized void start() throws StillRunningTimerException {
        if (isRunning) throw new StillRunningTimerException("Timer is still running you can't start it again");
        isRunning = true;
        startTime = System.currentTimeMillis();
        task = new Task();
        timer = new Timer(true);
        timer.scheduleAtFixedRate(task, 0, 1000);
    }

    /**
     * Stops the timer and cancels the internal {@link Timer} object.
     */
    public synchronized void stop() {
        if (isRunning) {
            isRunning = false;
            timer.cancel();
        }
    }

    /**
     * This inner class represents a task that periodically checks if a specified time limit has expired.
     */
    private class Task extends TimerTask {
        @Override
        public void run() {
            boolean toBeKilled = false;
            boolean expired = System.currentTimeMillis() - startTime > maxTime;
            if (expired) {
                if (isRunning) {
                    isRunning = false;
                    toBeKilled = true;
                    callback();
                }
            }
            if (toBeKilled) {
                timer.cancel();
            }
        }
    }

    /**
     * Represents the callback that is executed every time that the timer expires.
     * This is propagated to every {@link PlayerFiniteStateMachine} in order to be executed in the correct
     * state where the player arrived.
     */
    private void callback() {
        ArrayList<Player> players = new ArrayList<>(gameController.getGame().getActivePlayerList());
        for (Player player : players) {
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            finiteStateMachine.timerCallBack();
        }
    }

}


