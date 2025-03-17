package it.polimi.ingsw.model.components;

public class Shield extends ShipComponent {
    private boolean active;

    public Shield(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.active = false;
    }

    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }
}
/*
 * ANCORA DA REVISIONARE
 */