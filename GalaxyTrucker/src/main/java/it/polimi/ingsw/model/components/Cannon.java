package it.polimi.ingsw.model.components;

public class Cannon extends ShipComponent {

    private final boolean isDouble;
    private boolean active;

    public Cannon(Side north, Side south, Side east, Side west, Boolean isDouble) {
        super(north, south, east, west);
        this.isDouble = isDouble;
        this.active = false;
        super.setLoadType(LoadType.CANNON);
    }

    public float calculateFirepower() {
        if (!active) return 0.0f;
        float base = isDouble ? 2.0f : 1.0f;
        return (getNorth().getType() == SideType.CANNON_HEAD) ? base : base /2;
    }

    public void activate() { active = true; }
    public void deactivate() { active = false; }
}
/*
 * ANCORA DA REVISIONARE
 */

