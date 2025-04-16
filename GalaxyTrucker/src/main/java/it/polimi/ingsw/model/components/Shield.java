package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent {
    private boolean active;

    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
        this.setLoadType(LoadType.SHIELD);
    }

    public Shield(){}

    /**
     * Method for check if the Shield is Active or not
     * @return true if Shield it's active, false otherwise
     */
    public boolean isActive() { return active; }

    /**
     * Activate the Shield
     */
    public void activate(boolean active) { this.active = active; }
    /**
     * Deactivate the Shield
     */
    public void deactivate() { this.active = false; }
}