package it.polimi.ingsw.model.components;

public class Side  {
    private final SideType type;
    private boolean exposed;

    public Side(SideType type) {
        this.type = type;
        this.exposed = false;
    }

    public SideType getType() { return type; }
    public boolean isExposed() { return exposed; }
    public void setExposed(boolean exposed) { this.exposed = exposed; }
}
/*
 * ANCORA DA REVISIONARE
 */