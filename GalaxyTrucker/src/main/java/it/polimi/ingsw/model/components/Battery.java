package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Battery extends ShipComponent {
    private final int maxCharge;
    private int currentCharge;

    /**
     * Constructor of Battery
     * Set the 4 Side
     * Set maxCharge
     * Set loadType to BATTERY
     * @param north
     * @param south
     * @param east
     * @param west
     * @param maxCharge
     */
    public Battery(Side north, Side south, Side east, Side west, int maxCharge) {
        super(north, south, east, west);
        this.maxCharge = maxCharge;
        this.currentCharge = maxCharge;
        this.setLoadType(LoadType.BATTERY);
    }

    /**
     * Method for consumeCharges of the Battery
     * @param num, quantity of consume of the Battery
     * @return true if can consumeCharges, false otherwise
     */
    public boolean consumeCharges(int num) {
        if (maxCharge >= num) {
            currentCharge -= num;
            return true;
        }
        return false;
    }

    /**
     * Getter of the CurrentCharge
     * @return the currentCharge
     */
    public int getCurrentCharge() { return currentCharge; }
}
