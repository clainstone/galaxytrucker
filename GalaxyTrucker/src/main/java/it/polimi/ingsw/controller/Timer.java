package it.polimi.ingsw.controller;

import it.polimi.ingsw.model.board.FlightBoard;

/**Model's representation of the game timer
 * @author alessandro
 */
public class Timer {
    /**
     * it represents the Time since the timer has been started
     */
    private long startTime;
    private long maxTime;
    private int remainingTime;
    private FlightBoard flightBoard;
    public Timer(FlightBoard flightBoard) {
        this.flightBoard = flightBoard;
        maxTime = 100000;
    }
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
     * Change Game's state after the end of the last timer
     */
    public void notifyEnd() {
        if(flightBoard.getTimerPosition()==flightBoard.getTimerMaxSlots()){
           // flightBoard.getGame().setGameState(GameState.ENDBUILDING); //need to be fixed after the end of Game's implem.
        }
    }
}
