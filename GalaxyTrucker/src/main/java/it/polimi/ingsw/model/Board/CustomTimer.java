package it.polimi.ingsw.model.Board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.visitor.TimerVisitor;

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
    private FlightBoard flightBoard;
    private ReentrantLock lock;
    private volatile Boolean isRunning;
    private int maxTime;
    Task task;

    public CustomTimer(FlightBoard flightBoard, int maxTime) {
        this.flightBoard = flightBoard;
        lock = new ReentrantLock();
    }

    public void start() throws StillRunningTimerException {
        lock.lock();
        try {
            if (isRunning) throw new StillRunningTimerException("Timer is still running you can't start it again");
            else {
                isRunning = true;
                startTime = System.currentTimeMillis();
                task = new Task();
                timer = new Timer(true);
                timer.scheduleAtFixedRate(task, 0, 1000);
            }
        } finally {
            lock.unlock(); //serve per sbloccare il lucchetto in ogni caso
        }
    }


    //serve per quando tutti i giocatori devono passare alla fase di costruzione della nave e il timer
    //non serve piú
    public void stop() {
        lock.lock();
        if (isRunning) {
            isRunning = false;
            timer.cancel();
        }
        lock.unlock();
    }

    public class Task extends TimerTask {

        @Override
        public void run() {
            boolean toBeKilled = false;
            boolean expired = false;
            if (System.currentTimeMillis() - startTime > maxTime) {
                expired = true;
            }
            if (expired) {
                lock.lock();
                if (isRunning) {
                    isRunning = false;
                    toBeKilled = true;
                    callback();
                }
                lock.unlock();
            }
            if (toBeKilled) {
                timer.cancel();
            }
        }
    }

    private void callback() {
        Game game = flightBoard.getGame();
        for (Player player : game.getPlayerList()) {
            player.getLock().lock();
            try {
                PlayerFiniteStateMachine finiteStateMachine = player.getFiniteStateMachine();
                PlayerState currentState = finiteStateMachine.getCurrentState();
                TimerVisitor timerVisitor = new TimerVisitor();
                currentState.acceptTimerVisitor(timerVisitor);
            } finally {
                player.getLock().unlock();
            }
        }
    }
}


