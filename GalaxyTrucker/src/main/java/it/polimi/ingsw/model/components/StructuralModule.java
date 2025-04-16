package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class StructuralModule extends ShipComponent {

    public StructuralModule(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.setLoadType(LoadType.NONE);
    }


    public StructuralModule() {}
}