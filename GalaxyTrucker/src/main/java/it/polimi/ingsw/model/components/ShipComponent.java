package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.DtoTransformingCloneable;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * ShipComponent abstract class. A concrete instance of this class represents a component of a spaceship.
 *
 * @author Giosia Pacilli
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "name", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = AlienModule.class, name = "ALIEN_MODULE"),
        @JsonSubTypes.Type(value = Battery.class, name = "BATTERY"),
        @JsonSubTypes.Type(value = Cabin.class, name = "CABIN"),
        @JsonSubTypes.Type(value = Cannon.class, name = "CANNON"),
        @JsonSubTypes.Type(value = CargoBay.class, name = "CARGO_BAY"),
        @JsonSubTypes.Type(value = Engine.class, name = "ENGINE"),
        @JsonSubTypes.Type(value = Shield.class, name = "SHIELD"),
        @JsonSubTypes.Type(value = StructuralModule.class, name = "STRUCTURAL_MODULE"),
})
public abstract class ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private Side north;
    private Side south;
    private Side east;
    private Side west;
    private Coordinates coordinates;
    private LoadType loadType;
    private String name;
    private boolean isSoldered;
    private boolean canBePutBack;

    /**
     * Indicates the rotation of the ship component, this can be 0,90,180,270
     */
    private int rotationAngle;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Void constructor used to deserialize from a json file using Jackson library
     */
    public ShipComponent() {
        rotationAngle = 0;
    }

    /**
     * class constructor
     *
     * @param north North side of the component
     * @param south South side of the component
     * @param east  East side of the component
     * @param west  West side of the component
     */
    public ShipComponent(Side north, Side south, Side east, Side west) {
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
        this.coordinates = new Coordinates(0, 0);
        isSoldered = false;
        canBePutBack = true;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Retrieves if this ship component can be put back in the component pool
     *
     * @return {@code true} if it can be put back, {@code false} otherwise
     */
    public Boolean canBePutBack() {
        return canBePutBack;
    }

    /**
     * Rotate the component side clockwise or counterclockwise.<br>
     * <strong>Rotation logic:</strong>
     * <br>Clockwise: North → West → South → East → North
     * <br>Counterclockwise: North → East → South → West → North
     *
     * @param direction the rotation direction ({@link RotateDirection#CLOCKWISE} or {@link RotateDirection#COUNTERCLOCKWISE})
     * @throws IllegalArgumentException if direction is null or invalid
     */
    public void rotate(RotateDirection direction) throws IllegalArgumentException {
        Side temp;
        if (direction == null) {
            throw new IllegalArgumentException("Rotation direction invalid");
        }
        switch (direction) {
            case CLOCKWISE:
                temp = north;
                north = west;
                west = south;
                south = east;
                east = temp;
                rotationAngle = Math.floorMod(rotationAngle + 90, 360);

                break;
            case COUNTERCLOCKWISE:
                temp = north;
                north = east;
                east = south;
                south = west;
                west = temp;
                rotationAngle = Math.floorMod(rotationAngle - 90, 360);
                break;
            default:
                throw new IllegalArgumentException("Rotation direction invalid");
        }
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    public abstract void accept(PrintVisitor printVisitor);

/*================================GETTERS AREA==================================*/
    public String getId() {
        return id;
    }

    /**
     * Gets the north side of the component.
     *
     * @return the {@link Side} north
     */
    public Side getNorth() {
        return north;
    }

    /**
     * Gets the south side of the component.
     *
     * @return the {@link Side} south
     */
    public Side getSouth() {
        return south;
    }

    /**
     * Gets the east side of the component.
     *
     * @return the {@link Side} east
     */
    public Side getEast() {
        return east;
    }

    /**
     * Gets the west side of the component.
     *
     * @return the {@link Side} west
     */
    public Side getWest() {
        return west;
    }

    /**
     * Gets the coordinates of the component.
     *
     * @return the {@link Coordinates}
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Gets the load type of this component.
     *
     * @return the {@link LoadType} associated with this component
     */
    public LoadType getLoadType() {
        return loadType;
    }

    /**
     * Gets the name of the ship component.
     *
     * @return the name of the component
     */
    public String getName() {
        return name;
    }

    public Boolean getIsSoldered() {
        return isSoldered;
    }

    public int getRotationAngle() {
        return rotationAngle;
    }

//*================================SETTERS AREA==================================*/
    public void setId(String id) {
        this.id = id;
    }

    public void setNorth(Side north) {
        this.north = north;
    }

    public void setSouth(Side south) {
        this.south = south;
    }

    public void setEast(Side east) {
        this.east = east;
    }

    public void setWest(Side west) {
        this.west = west;
    }

    /**
     * Sets the coordinates of this component on the ship grid.
     *
     * @param coordinates the new coordinates
     */
    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    /**
     * Sets the load type of this component.
     *
     * @param loadType the new {@link LoadType} to assign
     */
    public void setLoadType(LoadType loadType) {
        this.loadType = loadType;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIsSoldered(Boolean isSoldered) {
        this.isSoldered = isSoldered;
    }

    /**
     * Sets whether the ship component can be returned to the component pool.
     *
     * @param canBePutBack true if the component can be put back into the pool, false otherwise
     */
    public void setCanBePutBack(Boolean canBePutBack) {
        this.canBePutBack = canBePutBack;
    }

    public void setRotationAngle(int rotationAngle) {
        this.rotationAngle = rotationAngle;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public ShipComponent clone() {
        try {
            ShipComponent shipComponent = (ShipComponent) super.clone();
            shipComponent.id = this.id;

            if (this.north != null) {
                shipComponent.north = this.north.clone();
            } else {
                shipComponent.north = null;
            }

            if (this.south != null) {
                shipComponent.south = this.south.clone();
            } else {
                shipComponent.south = null;
            }

            if (this.east != null) {
                shipComponent.east = this.east.clone();
            } else {
                shipComponent.east = null;
            }

            if (this.west != null) {
                shipComponent.west = this.west.clone();
            } else {
                shipComponent.west = null;
            }

            if (this.coordinates != null) {
                shipComponent.coordinates = this.coordinates.clone();
            } else {
                shipComponent.coordinates = null;
            }

            shipComponent.loadType = this.loadType;
            shipComponent.name = this.name;
            shipComponent.isSoldered = this.isSoldered;
            shipComponent.canBePutBack = this.canBePutBack;
            return shipComponent;

        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Cannot clone object: " + e.getMessage());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShipComponent that = (ShipComponent) o;
        return Objects.equals(id, that.id);
    }

}