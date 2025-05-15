package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Represents a cannon component that contributes to ship's firepower.
 * @author Giosia Pacilli
 */

public class Cannon extends ShipComponent implements Serializable {

    private boolean isDouble;
    private boolean isActive;
    /**
     * Constructor of Cannon
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     * @param isDouble is a boolean type
     */
    public Cannon(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.setLoadType(LoadType.CANNON);
    }
    public Cannon(){}

    /**
     * Check if it's Double
     */
    public boolean isDouble() { return this.isDouble; }
    public void setIsDouble(boolean value) {
        this.isDouble = value;
    }

    /**
     * Check if the Cannon is active
     * Check if the Cannon is double
     * @return the FirePower of the Cannon
     */
    public float calculateFirepower() {
        float base = isDouble ? 2.0f : 1.0f;
        return (getNorth().getType() == SideType.CANNON_HEAD) ? base : base /2;
    }

    /**
     * Activates the cannon, setting it to an active state.
     */
    public void activate(){
        isActive = true;
    }

    /**
     * Deactivates the cannon by setting its state to inactive.
     */
    public void deactivate(){
        isActive = false;
    }

    /**
     * Determines if the Cannon is active and is configured as a double cannon.
     * @return true if the Cannon is both active and double, false otherwise.
     */
    public boolean isActive() {
        return this.isActive;
    }
}
