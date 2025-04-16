package it.polimi.ingsw.model.board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.visitor.TimerVisitor;

import java.util.Timer;
import java.util.TimerTask;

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
    private long maxTime;
    private Timer timer;
    private FlightBoard flightBoard;

    public CustomTimer(FlightBoard flightBoard, int maxTime) {
        this.flightBoard = flightBoard;
        this.maxTime = maxTime;
        this.timer = new Timer();
    }

    public void start() {
        this.startTime = System.currentTimeMillis();
        Task task = new Task();
        timer.scheduleAtFixedRate(task, 0, 10);
    }

    //serve per quando tutti i giocatori devono passare alla fase di costruzione della nave e il timer
    //non serve piú
    public void stop() {
        timer.cancel();
    }

    public class Task extends TimerTask {
        @Override
        public void run() {
            if (System.currentTimeMillis() - startTime > maxTime) {
                callback();
                timer.cancel();
            }
        }
    }

    public void callback() {
        Game game = flightBoard.getGame();
        for(Player player : game.getPlayerList()){
            player.getLock().lock();
            PlayerFiniteStateMachine finiteStateMachine = player.getFiniteStateMachine();
            PlayerState currentState = finiteStateMachine.getCurrentState();
            TimerVisitor timerVisitor = new TimerVisitor();
            currentState.acceptTimerVisitor(timerVisitor);


            player.getLock().unlock();
        }
    }

}


