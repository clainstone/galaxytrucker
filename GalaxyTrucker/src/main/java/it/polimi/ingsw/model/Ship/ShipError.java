package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.components.Coordinates;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents an error in the ship placement. Every of these errors is associated with a specific position in the ship
 * and with an error type.
 */
public class ShipError implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static Logger logger = LogManager.getLogger(ShipError.class);
    private final Coordinates coordinates;
    private final AssemblyErrorType assemblyErrorType;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param coordinates       the coordinates of the component
     * @param assemblyErrorType the type of error related
     */
    public ShipError(Coordinates coordinates, AssemblyErrorType assemblyErrorType) {
        this.coordinates = coordinates;
        this.assemblyErrorType = assemblyErrorType;
    }

/*================================GETTERS AREA==================================*/
    /**
     * Returns coordinates where the error occurred
     *
     * @return the coordinates where the error happened
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Gets the type of the error
     *
     * @return the enum {@code AssemblyErrorType} of the error that have occurred
     */
    public AssemblyErrorType getAssemblyErrorType() {
        return assemblyErrorType;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public ShipError clone() {
        try {
            ShipError clone = (ShipError) super.clone();
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShipError shipError = (ShipError) o;
        return coordinates.equals(shipError.coordinates) && assemblyErrorType == shipError.assemblyErrorType;
    }


}
