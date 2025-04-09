package it.polimi.ingsw.model.components;

/**
 * Represents a cannon component that contributes to ship's firepower.
 * @author Giosia Pacilli
 */

public class Cannon extends ShipComponent {

    private  boolean isDouble;
    private boolean active;

    /**
     * Constructor of Cannon
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     * @param isDouble is a boolean type
     */
    public Cannon(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.active = false;
        this.setLoadType(LoadType.CANNON);
    }
    public Cannon(){}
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

    /**
     * Check if it's Double
     */
    public boolean isDouble() { return this.isDouble; }

    public void setIsDouble(String value) {
        this.isDouble = Boolean.parseBoolean(value);
    }

    public boolean getIsActive(){
        return this.active;
    }



}
