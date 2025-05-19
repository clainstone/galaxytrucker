package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * @author Giosia Pacilli
 */

public class StructuralModule extends ShipComponent implements Serializable, Cloneable {

    public StructuralModule(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.setLoadType(LoadType.NONE);
    }
    public StructuralModule() {}

    public StructuralModule clone() {
        return (StructuralModule) super.clone();
    }
}