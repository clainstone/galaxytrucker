package it.polimi.ingsw.model.components;

import java.io.Serializable;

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

    /**
     * Method private for consumeCharges of the Battery.
     * Activate Shield - Double Cannon - Double Engine consume 1 charge.
     */
    private void consumeCharges() {
        if (currentCharge >= 1) {
            currentCharge -= 1;
        }
    }
    public void consumeOneCharge() {
        this.consumeCharges();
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
}
