package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent implements Serializable {
    private boolean active;

    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
    }
    public Shield(){
        this.setLoadType(LoadType.SHIELD);
    }

    /**
     * Activate the Shield
     */
    public void activate() { this.active = true; }
    /**
     * Deactivate the Shield
     */
    public void deactivate() { this.active = false; }
    /**
     * Method for check if the Shield is Active or not
     * @return true if Shield it's active, false otherwise
     */
    public boolean isActive() { return active; }
}