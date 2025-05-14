package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.NotFoundException;

import java.io.Serializable;
import java.util.EmptyStackException;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

public class Battery extends ShipComponent implements Serializable {
    private int maxCharge; //Massimo 2 - 3 cariche
    private int currentCharge;

    public Battery(Side north, Side south, Side east, Side west, int maxCharge) {
        super(north, south, east, west);
        this.maxCharge = maxCharge;
        this.currentCharge = maxCharge;
        this.setLoadType(LoadType.BATTERY);
    }
    public Battery(){
        this.setLoadType(LoadType.BATTERY);
    }

    /**
     *  Gets maximum charge capability of this component
     * @return the value of maxCharge attribute
     */
    public int getMaxCharge() {
        return maxCharge;
    }
    public void setMaxCharge(int maxCharge) {
        this.maxCharge = maxCharge;
    }
    /**
     * Getter of the CurrentCharge
     * @return the currentCharge
     */
    public int getCurrentCharge() {
        return currentCharge;
    }
    public void setCurrentCharge(int currentCharge) {
        this.currentCharge = currentCharge;
    }


    public void consumeOneCharge() {
        currentCharge--;
    }
    public boolean hasCharge() {
        return currentCharge > 0;
    }
    public boolean isFull() {
        return currentCharge == maxCharge;
    }
    public boolean isEmpty() {
        return currentCharge == 0;
    }

    /**
     * Recharges the battery to its maximum capacity.
     */
    public void fillToMaxCharge() {
        currentCharge = maxCharge;
    }

    /**
     * Resets the battery's current charge to zero.
     */
    public void reset(){
        currentCharge = 0;
    }

    public void removeACharge() throws EmptyCoordinatesException {
        if(currentCharge > 0){
            currentCharge--;
        }
        else throw new EmptyCoordinatesException("This battery container is empty");
    }
}
