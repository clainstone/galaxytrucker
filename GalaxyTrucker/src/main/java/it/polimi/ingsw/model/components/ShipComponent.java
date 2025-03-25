package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public abstract class ShipComponent {

    private Side north;
    private Side south;
    private Side east;
    private Side west;
    private Coordinates coordinates;
    private LoadType loadType;

    /**
     * Constructor of ShipComponent
     * Set the 4 Side
     * Set default Coordinates to [0,0]
     * Set LoadType default to NONE
     * @param north
     * @param south
     * @param east
     * @param west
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
     * Getter North
     * @return north
     */
    public Side getNorth() { return north; }

    /**
     * Getter South
     * @return south
     */
    public Side getSouth() { return south; }

    /**
     * Getter East
     * @return east
     */
    public Side getEast() { return east; }

    /**
     * Getter West
     * @return west
     */
    public Side getWest() { return west; }

    /**
     * Getter Coordinates
     * @return coordinates
     */
    public Coordinates getCoordinates() { return coordinates; }

    /**
     * Getter LoadType
     * @return loadtype
     */
    public LoadType getLoadType() { return loadType; }

    /**
     * Setter Cooordinates
     * @param coordinates
     * @return cooordinates
     */
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    /**
     * Setter LoadType
     * @param loadType
     * @return loadtype
     */
    public void setLoadType(LoadType loadType) { this.loadType = loadType; }

    /**
     * Rotate the component side specified in direction
     * @param direction could be CLOCKWISE - COUNTERCLOCKWISE
     * @throws IllegalArgumentException if direction is invalid or null
     */
    public void rotate(RotateDirection direction) {
        try {
            if(direction == null) { throw new IllegalArgumentException("Direction cannot be null"); }
            Side temp;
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
                    throw new IllegalArgumentException("Invalid direction: " + direction);
            }
        } catch (IllegalArgumentException e) { System.err.println("Rotation error: " + e.getMessage()); }
    }
}