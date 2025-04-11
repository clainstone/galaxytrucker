package it.polimi.ingsw.model.board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**Model's representation of the game timer
 * @author alessandro
 */
@JsonIgnoreProperties(value = {"flightBoard"})
public class Timer {
    /**
     * it represents the Time since the timer has been started
     */
    private long startTime;
    private long maxTime;
    private int remainingTime;
    private FlightBoard flightBoard;
    public Timer(FlightBoard flightBoard, int maxTime) {
        this.flightBoard = flightBoard;
        this.maxTime = maxTime;
        remainingTime = 0;
        startTime = System.currentTimeMillis();
    }

    /**
     * Default constructor used by Jackson
     */
    public Timer(){}
    /**
     * Starts the timer with maxTime capacity
     */

    public void start() {
        while (true) {
            if (System.currentTimeMillis() - startTime < maxTime)
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            else {
                remainingTime = 0;
                break;
            }
        }
        notifyEnd();
    }
    /**
     *
     * @return the time left in the timer
     */
    public long getRemainingTime() {
    return maxTime - (System.currentTimeMillis() - startTime);
    }

    /**
     * Gets the maximum time set for the timer.
     * @return the maximum time in milliseconds as a long value
     */
    public long getMaxTime() {
        return maxTime;
    }

    /**
     * Gets the global time when the timer has been started
     * @return the value of startTime variable
     */

    public long getStartTime() {
        return startTime;
    }

    /**
     * Gets the FlightBoard instance associated with the timer.
     * @return the FlightBoard object linked to this timer
     */
    public FlightBoard getFlightBoard() {
        return flightBoard;
    }



    /**
     * Change Game's state after the end of the last timer
     */
    public void notifyEnd() {
        if(flightBoard.getTimerPosition()==flightBoard.getTimerMaxSlots()){
           // flightBoard.getGame().setGameState(GameState.ENDBUILDING); //need to be fixed after the end of Game's implem.
        }
    }
}
