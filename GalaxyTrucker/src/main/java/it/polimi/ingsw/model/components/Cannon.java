package it.polimi.ingsw.model.components;

/**
 * Represents a cannon component that contributes to ship's firepower.
 * @author Giosia Pacilli
 */

public class Cannon extends ShipComponent {

    private  boolean isDouble;
    private boolean active;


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
