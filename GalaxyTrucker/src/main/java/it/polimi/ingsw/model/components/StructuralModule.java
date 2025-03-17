package it.polimi.ingsw.model.components;

public class StructuralModule extends ShipComponent {
    public StructuralModule(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        super.setLoadType(LoadType.NONE);
    }
}
/*
 * ANCORA DA REVISIONARE
 */