package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;


/**
 * @author Giosia Pacilli
 */

public class Battery extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final static Logger logger = LogManager.getLogger(Battery.class);
    private int maxCharge; //Massimo 2 - 3 cariche
    private int currentCharge;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor
     *
     * @param north     North side of the component
     * @param south     South side of the component
     * @param east      East side of the component
     * @param west      West side of the component
     * @param maxCharge max charge of the battery
     */
    public Battery(Side north, Side south, Side east, Side west, int maxCharge) {
        super(north, south, east, west);
        this.maxCharge = maxCharge;
        this.currentCharge = maxCharge;
        this.setLoadType(LoadType.BATTERY);
    }

    /**
     * empty Class constructor
     */
    public Battery() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Decreases the current charge of the battery by one unit.
     * If the current charge becomes negative after decrementing, an error is logged.
     */
    public void consumeOneCharge() {
        currentCharge--;
        if (currentCharge < 0) logger.error("Charge can't be negative");
    }

    /**
     * Determines if the battery currently has any charge remaining.
     *
     * @return true if the battery's current charge is greater than zero, false otherwise.
     */
    public boolean hasCharge() {
        return currentCharge > 0;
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
    public void reset() {
        currentCharge = 0;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gets maximum charge capability of this component
     *
     * @return the value of maxCharge attribute
     */
    public int getMaxCharge() {
        return maxCharge;
    }

    /**
     * Getter of the CurrentCharge
     *
     * @return the currentCharge
     */
    public int getCurrentCharge() {
        return currentCharge;
    }

    /**
     * Checks if the battery is fully charged.
     *
     * @return true if the current charge equals the maximum charge, false otherwise.
     */
    @JsonIgnore
    public boolean isFull() {
        return currentCharge == maxCharge;
    }

    /**
     * Checks if the battery is empty, meaning it has no remaining charge.
     *
     * @return true if the current charge of the battery is zero, false otherwise.
     */
    @JsonIgnore
    public boolean isEmpty() {
        return currentCharge == 0;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Battery clone() {
        Battery clone = (Battery) super.clone();
        clone.maxCharge = this.maxCharge;
        clone.currentCharge = this.currentCharge;
        return clone;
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
