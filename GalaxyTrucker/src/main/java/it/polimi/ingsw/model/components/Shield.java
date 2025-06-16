package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.client.tui.PrintVisitor;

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


    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
        this.protectedDirections = new ArrayList<>();
    }
    public Shield() {
    }

    @Override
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

    /**
     * Retrieves the list of directions protected by the shield.
     * This method returns a new ArrayList instance containing the directions stored in the protectedDirections field.
     *
     * @return a new ArrayList containing the directions currently protected by the shield.
     */
    public ArrayList<Direction> getProtectedDirections() {
        return new ArrayList<>(protectedDirections);
    }


    public void setProtectedDirections(ArrayList<Direction> protectedDirections) {
        this.protectedDirections = protectedDirections;
    }

    @Override
    public void rotate(RotateDirection direction) {
        ArrayList<Direction> newDirections = new ArrayList<>();
        for (Direction d : protectedDirections) {
            newDirections.add(d.rotate(direction));
        }
        protectedDirections = newDirections;
        super.rotate(direction);
    }

    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}