package it.polimi.ingsw.model.components;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

public class Battery extends ShipComponent {
    private int maxCharge;
    private int currentCharge = 0;

    public Battery(Side north, Side south, Side east, Side west, int maxCharge) {
        super(north, south, east, west);
        this.maxCharge = maxCharge;
        this.currentCharge = maxCharge;
        this.setLoadType(LoadType.BATTERY);
    }

    public Battery(){}
    /**
     * Method for consumeCharges of the Battery
     * @param num, quantity of consume of the Battery
     * @return true if can consumeCharges, false otherwise
     */
    public boolean consumeCharges(int num) {
        if (currentCharge >= num) {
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

    /**
     * Gets maximum charge capability of this component
     * @return the value of maxCharge attribute
     */
    public int getMaxCharge() { return maxCharge; }

}
