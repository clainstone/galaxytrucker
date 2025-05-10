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
 * Model's representation of the game timer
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

    public synchronized void start() throws StillRunningTimerException {
        if (isRunning) throw new StillRunningTimerException("Timer is still running you can't start it again");
        isRunning = true;
        startTime = System.currentTimeMillis();
        task = new Task();
        timer = new Timer(true);
        timer.scheduleAtFixedRate(task, 0, 1000);
    }

    public synchronized void stop() {
        if (isRunning) {
            isRunning = false;
            timer.cancel();
        }
    }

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

    private void callback() {
        ArrayList<Player> players = new ArrayList<>(gameController.getGame().getActivePlayerList());
        for (Player player : players) {
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            finiteStateMachine.timerCallBack();
        }
    }

}


