package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;

/**
 * Da rivedere
 *
 * @author Giosia Pacilli
 */

public class Engine extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private boolean isDouble;
    private boolean isActive;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructor of Engine
     *
     * @param north    indicates what Side is on the north side of the ShipComponent
     * @param south    indicates what Side is on the south side of the ShipComponent
     * @param east     indicates what Side is on the east side of the ShipComponent
     * @param west     indicates what Side is on the west side of the ShipComponent
     * @param isDouble indicate if the cannon is Double
     */
    public Engine(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.setLoadType(LoadType.ENGINE);
    }

    /**
     * Empty class constructor
     */
    public Engine() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Method for calculate the Power of the Engine
     * Check if the Engine is Double and if it's active and
     *
     * @return the power of the engine
     */
    public int calculatePower() {
        return isDouble && isActive ? 2 : 1;
    }

    /**
     * Activate the Engine
     */
    public void activate() {
        isActive = true;
    }

    /**
     * Deactivate the Engine
     */
    public void deactivate() {
        isActive = false;
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter active mode of the engine
     *
     * @return isActive
     */
    public boolean getIsActive() {
        return isActive;
    }

    /**
     * gets if the engine is double or not
     *
     * @return
     */
    public boolean isDouble() {
        return isDouble;
    }

//*================================SETTERS AREA==================================*/
    /**
     * sets if the engine is double or not
     *
     * @param value
     */
    public void setIsDouble(boolean value) {
        this.isDouble = value;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Engine clone() {
        Engine engine = (Engine) super.clone();
        engine.isDouble = this.isDouble;
        engine.isActive = this.isActive;
        return engine;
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