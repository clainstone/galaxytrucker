package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.Card.Direction;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent implements Serializable, Cloneable {
    private boolean active;

    //Protected directions by this shield when active
    private ArrayList<Direction> protectedDirections;


    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
    }

    public Shield() {
    }

    public Shield clone()  {
        Shield shield = (Shield) super.clone();
        shield.active = this.active;
        if (this.protectedDirections != null) shield.protectedDirections = new ArrayList<>(this.protectedDirections);
        return shield;
    }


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

    /**
     * Method for check if the Shield is Active or not
     *
     * @return true if Shield it's active, false otherwise
     */
    public boolean isActive() {
        return active;
    }


    @Override
    public void rotate(RotateDirection direction) {
        for (Direction d : protectedDirections) {
            d.rotate(direction);
        }
        super.rotate(direction);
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

}