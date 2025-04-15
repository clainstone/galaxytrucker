package it.polimi.ingsw.model.components;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

public class Engine extends ShipComponent {
    private boolean isDouble;
    private boolean isActive;

    public Engine(){}
    /**
     * Method for calculate the Power of the Engine
     * Check if the Engine is Double and if it's active and
     * @return the power of the engine
     */
    public int calculatePower() {
        return (isDouble && isActive) ? 2 : 1;
    }

    /**
     * Activate the Engine
     */
    public void activate() { isActive = true; }

    /**
     * Deactivate the Engine
     */
    public void deactivate() { isActive = false; }

    public boolean getisActive() { return isActive; }

    public void setisDouble(String value) {
        this.isDouble = Boolean.parseBoolean(value);
    }

    public boolean getisDouble() { return isDouble; }

}