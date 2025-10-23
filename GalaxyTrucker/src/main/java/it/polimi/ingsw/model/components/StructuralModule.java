package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Giosia Pacilli
 */

public class StructuralModule extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;

/*================================CONSTRUCTORS AREA==================================*/
    public StructuralModule(Side north, Side south, Side east, Side west) {
        super(north, south, east, west);
        this.setLoadType(LoadType.NONE);
    }

    public StructuralModule() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    public StructuralModule clone() {
        return (StructuralModule) super.clone();
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}