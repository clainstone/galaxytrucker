package it.polimi.ingsw.model.components;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

public class Shield extends ShipComponent {
    private boolean active;

    /**
     * Constructor of Shield
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     */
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