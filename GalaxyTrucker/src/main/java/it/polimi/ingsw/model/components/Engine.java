package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Engine extends ShipComponent {
    private final boolean isDouble;
    private boolean isActive;

    /**
     * Constructor of Engine
     * Set the 4 Side
     * Set if it's Double
     * Set loadType to ENGINE
     * @param north
     * @param south
     * @param east
     * @param west
     * @param isDouble
     */
    public Engine(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.setLoadType(LoadType.ENGINE);
    }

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
}