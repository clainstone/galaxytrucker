package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a cannon component that contributes to ship's firepower.
 *
 * @author Giosia Pacilli
 */

public class Cannon extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private boolean isDouble;
    private boolean isActive;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructor of Cannon
     *
     * @param north    indicates what Side is on the north side of the ShipComponent
     * @param south    indicates what Side is on the south side of the ShipComponent
     * @param east     indicates what Side is on the east side of the ShipComponent
     * @param west     indicates what Side is on the west side of the ShipComponent
     * @param isDouble is a boolean type
     */
    public Cannon(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.setLoadType(LoadType.CANNON);
    }

    /**
     * Empty class constructor
     */
    public Cannon() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Check if the Cannon is active
     * Check if the Cannon is double
     *
     * @return the FirePower of the Cannon
     */
    public float calculateFirepower() {
        return (isDouble ? 2.0f : 1.0f) * (getNorth().getType() == SideType.CANNON_HEAD ? 1.0f : 0.5f);
    }

    /**
     * Activates the cannon, setting it to an active state.
     */
    public void activate() {
        isActive = true;
    }

    /**
     * Deactivates the cannon by setting its state to inactive.
     */
    public void deactivate() {
        isActive = false;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Determines if the Cannon is active and is configured as a double cannon.
     *
     * @return true if the Cannon is both active and double, false otherwise.
     */
    public boolean getIsActive() {
        return this.isActive;
    }

    /**
     * Check if it's Double
     */
    public boolean isDouble() {
        return this.isDouble;
    }

//*================================SETTERS AREA==================================*/
    public void setIsDouble(boolean value) {
        this.isDouble = value;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Cannon clone() {
        Cannon cannon = (Cannon) super.clone();
        cannon.isDouble = this.isDouble;
        cannon.isActive = this.isActive;
        return cannon;
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}
