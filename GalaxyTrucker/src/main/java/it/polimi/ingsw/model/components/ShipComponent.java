package it.polimi.ingsw.model.components;

abstract class ShipComponent {

    private Side north;
    private Side south;
    private Side east;
    private Side west;
    private Coordinates coordinates;
    private LoadType loadType;

    public ShipComponent(Side north, Side south, Side east, Side west) {
        this.north = north;
        this.south = south;
        this.east = east;
        this.west = west;
        this.coordinates = new Coordinates(0, 0);
        this.loadType = LoadType.NONE;
    }

    /**
     *
     * @return
     */
    public Side getNorth() {
        return north;
    }

    public Side getSouth() {
        return south;
    }

    public Side getEast() {
        return east;
    }

    public Side getWest() {
        return west;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public LoadType getLoadType() {
        return loadType;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public void setLoadType(LoadType loadType) {
        this.loadType = loadType;
    }

    /**
     *
     * @param direction
     *
     */
    public void rotate(RotateDirection direction) {
        try {
            if(direction == null) {
                throw new IllegalArgumentException("Direction cannot be null");
            }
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
        } catch (IllegalArgumentException e) {
            System.err.println("Rotation error: " + e.getMessage());
        }
    }
}
/*
 * ANCORA DA REVISIONARE
 */