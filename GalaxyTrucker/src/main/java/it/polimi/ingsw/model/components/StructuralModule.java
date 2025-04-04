package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class StructuralModule extends ShipComponent {
    /**
     * Constructor of StructuralModule
     * Set the 4 Side
     * Set loadType to NONE
     * @param north
     * @param south
     * @param east
     * @param west
     */
    public StructuralModule(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.setLoadType(LoadType.NONE);
    }

    public StructuralModule() {}
}