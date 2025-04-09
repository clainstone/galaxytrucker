package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.model.card.*;

/**
 * Abstract class representing a component of a spaceship defining:
 * <ul>
 *     <strong>Side</strong><br><strong>Position</strong><br><strong>LoadType</strong>
 * </ul>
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
public abstract class ShipComponent {
    private String id;
    private Side north;
    private Side south;
    private Side east;
    private Side west;
    private Coordinates coordinates;
    private LoadType loadType;
    private String name;

    /**
     * Constructs a ship component with specified sides and default values.
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     */
    public ShipComponent(Side north, Side south, Side east, Side west) {
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
        this.coordinates = new Coordinates(0, 0);
        this.loadType = LoadType.NONE;
    }

    /**
     * Void constructor used to deserialize from a json file using Jackson library
     */
    public ShipComponent() {}

    /**
     * Gets the north side of the component.
     * @return the {@link Side} north
     */
    public Side getNorth() { return north; }
    public void setNorth(Side north) { this.north = north; }
    /**
     * Gets the south side of the component.
     * @return the {@link Side} south
     */
    public Side getSouth() { return south; }
    public void setSouth(Side south) { this.south = south; }
    /**
     * Gets the east side of the component.
     * @return the {@link Side} east
     */
    public Side getEast() { return east; }
    public void setEast(Side east) { this.east = east; }
    /**
     * Gets the west side of the component.
     * @return the {@link Side} west
     */
    public Side getWest() { return west; }
    public void setWest(Side west) { this.west = west; }
    /**
     * Gets the coordinates of the component.
     * @return the {@link Coordinates}
     */
    public Coordinates getCoordinates() { return coordinates; }
    /**
     * Gets the load type of this component.
     * @return the {@link LoadType} associated with this component
     */
    public LoadType getLoadType() { return loadType; }
    public void setLoadType(String loadType) { this.loadType = LoadType.valueOf(loadType); } //this is used to deserialize json files
    /**
     * Sets the coordinates of this component on the ship grid.
     * @param coordinates the new coordinates
     */
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    /**
     * Sets the load type of this component.
     * @param loadType the new {@link LoadType} to assign
     */
    public void setLoadType(LoadType loadType) { this.loadType = loadType; }

    /**
     * Rotate the component side clockwise or counterclockwise.<br>
     * <strong>Rotation logic:</strong>
     *      <br>Clockwise: North → West → South → East → North
     *      <br>Counterclockwise: North → East → South → West → North
     * @param direction the rotation direction ({@link RotateDirection#CLOCKWISE} or {@link RotateDirection#COUNTERCLOCKWISE})
     * @throws IllegalArgumentException if direction is null or invalid
     */
    public void rotate(RotateDirection direction) throws IllegalArgumentException {
        Side temp;
        if (direction == null) { throw new IllegalArgumentException("Direction cannot be null"); }
        switch (direction) {
            case CLOCKWISE:
                temp = north;
                north = west;
                west = south;
                south = east;
                east = temp;
                break;
            case COUNTERCLOCKWISE:
                temp = north;
                north = east;
                east = south;
                south = west;
                west = temp;
                break;
            default:
                throw new IllegalArgumentException("Rotation direction invalid");
        }
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    /**
     * Gets the name of the ship component.
     * @return the name of the component
     */
    public String getName(){
        return name;
    }
}