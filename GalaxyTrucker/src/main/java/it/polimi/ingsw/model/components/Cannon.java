package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Cannon extends ShipComponent {

    private final boolean isDouble;
    private boolean active;

    /**
     * Constructor of Cannon
     * Set the 4 Side
     * Set if it's Double
     * Set default boolean active to false
     * Set loadType to CANNON
     * @param north
     * @param south
     * @param east
     * @param west
     * @param isDouble
     */
    public Cannon(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.active = false;
        this.setLoadType(LoadType.CANNON);
    }

    /**
     * Check if the Cannon is active
     * Check if the Cannon is double
     * @return the FirePower of the Cannon
     */
    public float calculateFirepower() {
        if (!active) return 0.0f;
        float base = isDouble ? 2.0f : 1.0f;
        return (getNorth().getType() == SideType.CANNON_HEAD) ? base : base /2;
    }

    /**
     * Activate the Cannon
     */
    public void activate() { active = true; }

    /**
     * Deactivate the Cannon
     */
    public void deactivate() { active = false; }
}
