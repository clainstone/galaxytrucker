package it.polimi.ingsw.model.components;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent {
    private boolean active;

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