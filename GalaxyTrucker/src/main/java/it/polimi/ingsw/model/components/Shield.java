package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent {
    private boolean active;

    /**
     * Constructor of Shield
     * Set the 4 Side
     * Set active default to false
     * Set loadType to SHIELD
     * @param north
     * @param south
     * @param east
     * @param west
     */
    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
    }

    /**
     * Method for check if the Shield is Active or not
     * @return true if Shield it's active, false otherwise
     */
    public boolean isActive() { return active; }

    /**
     * Activate the Shield
     */
    public void setActive(boolean active) { this.active = active; }
    /**
     * Deactivate the Shield
     */
    public void deactivate() { this.active = false; }
}
/*
 * ANCORA DA REVISIONARE
 */