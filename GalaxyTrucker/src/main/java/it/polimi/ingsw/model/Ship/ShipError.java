package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.components.Coordinates;

import java.io.Serializable;

/**
 * Represents an error in the ship placement. Every of these errors is associated with a specific position in the ship
 * and with an error type.
 */
public class ShipError implements Serializable {
    private final Coordinates coordinates;
    private final AssemblyErrorType assemblyErrorType;

    public ShipError(Coordinates coordinates, AssemblyErrorType assemblyErrorType) {
        this.coordinates = coordinates;
        this.assemblyErrorType = assemblyErrorType;
    }

    /**
     * Returns coordinates where the error occurred
     * @return the coordinates where the error happened
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Gets the type of the error
     * @return the enum {@code AssemblyErrorType} of the error that have occurred
     */
    public AssemblyErrorType getAssemblyErrorType() {
        return assemblyErrorType;
    }


}
