package it.polimi.ingsw.model.components;

public class Engine extends ShipComponent {
    private final boolean isDouble;
    private boolean isActive;

    public Engine(Side north, Side south, Side east, Side west, boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        super.setLoadType(LoadType.ENGINE);
    }

    public int calculatePower() {
        return (isDouble && isActive) ? 2 : 1;
    }

    public void activate() { isActive = true; }
    public void deactivate() { isActive = false; }
}
/*
 * ANCORA DA REVISIONARE
 */