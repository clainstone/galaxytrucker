package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedList;

/**
 * JAVADOC CHECKED(temp note)
 * AlienModule class. An instance of this class represents an AlienModule, a component of the ship which makes cabins habitable by aliens. Prova
 *
 * @author Daniele Panza
 */
@JsonIgnoreProperties({"connectedCabins"})
public class AlienModule extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private AlienColor color;
    private transient LinkedList<Cabin> connectedCabins;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     */
    public AlienModule() {
    }

    /**
     * class constructor
     *
     * @param north North side of the component
     * @param south South side of the component
     * @param east  East side of the component
     * @param west  West side of the component
     * @param color color of the alien
     */
    public AlienModule(Side north, Side south, Side east, Side west, AlienColor color) {
        super(north, south, east, west);
        this.color = color;
        connectedCabins = new LinkedList<>();
        super.setLoadType(LoadType.ALIEN);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gives info on what is the color of the AlienModule.
     *
     * @return the color of the AlienModule, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of the alien's color
     *
     * @param color
     */
    public void setColor(AlienColor color) {
        this.color = color;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public AlienModule clone() {
        AlienModule clone = (AlienModule) super.clone();
        clone.color = this.color;
        return clone;
    }

    /**
     * accept method for the visitor pattern for the print visitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}