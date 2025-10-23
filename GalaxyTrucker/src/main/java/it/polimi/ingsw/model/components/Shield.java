package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private boolean active;
    private ArrayList<Direction> protectedDirections; //Protected directions by this shield when active

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor
     *
     * @param north North side of the component
     * @param south South side of the component
     * @param east  East side of the component
     * @param west  West side of the component
     */
    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
        this.protectedDirections = new ArrayList<>();
    }

    /**
     * Emptu class constructor
     */
    public Shield() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Activate the Shield
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Deactivate the Shield
     */
    public void deactivate() {
        this.active = false;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Method for check if the Shield is Active or not
     *
     * @return true if Shield it's active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Retrieves the list of directions protected by the shield.
     * This method returns a new ArrayList instance containing the directions stored in the protectedDirections field.
     *
     * @return a new ArrayList containing the directions currently protected by the shield.
     */
    public ArrayList<Direction> getProtectedDirections() {
        return new ArrayList<>(protectedDirections);
    }

//*================================SETTERS AREA==================================*/
    /**
     * sets the protected coordinates of the ship
     *
     * @param protectedDirections
     */
    public void setProtectedDirections(ArrayList<Direction> protectedDirections) {
        this.protectedDirections = protectedDirections;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Shield clone() {
        Shield shield = (Shield) super.clone();
        shield.active = this.active;
        if (this.protectedDirections != null) shield.protectedDirections = new ArrayList<>(this.protectedDirections);
        return shield;
    }

    /**
     * this method allows the player to rotate the component after the placement
     *
     * @param direction the rotation direction ({@link RotateDirection#CLOCKWISE} or {@link RotateDirection#COUNTERCLOCKWISE})
     */
    @Override
    public void rotate(RotateDirection direction) {
        ArrayList<Direction> newDirections = new ArrayList<>();
        for (Direction d : protectedDirections) {
            newDirections.add(d.rotate(direction));
        }
        protectedDirections = newDirections;
        super.rotate(direction);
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