package it.polimi.ingsw.model.components;

public class Battery extends ShipComponent {
    private final int maxCharge;
    private int currentCharge;

    public Battery(Side north, Side south, Side east, Side west, int maxCharge) {
        super(north, south, east, west);
        this.maxCharge = maxCharge;
        this.currentCharge = maxCharge;
        super.setLoadType(LoadType.BATTERY);
    }

    public boolean consumeCharges(int num) {
        if (maxCharge >= num) {
            currentCharge -= num;
            return true;
        }
        return false;
    }
}
/*
 * ANCORA DA REVISIONARE
 */