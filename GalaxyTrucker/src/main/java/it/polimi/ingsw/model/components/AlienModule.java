package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.others.AlienColor;

import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JAVADOC CHECKED(temp note)
 * AlienModule class. An instance of this class represents an AlienModule, a component of the ship which makes cabins habitable by aliens.
 * @author Daniele Panza
 */
public class AlienModule extends ShipComponent{
    private AlienColor color;
    private LinkedList<Cabin> connectedCabins;

    /**
     * Class constructor.
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     * @param color indicates what is the color of this AlienModule.
     */
    public AlienModule(Side north, Side south, Side east, Side west, AlienColor color) {
        super(north, south, east, west);
        this.color = color;
        this.connectedCabins = new LinkedList<>();
        super.setLoadType(LoadType.ALIEN);
    }

    /**
     * Class constructor.
     */
    public AlienModule(){}

    /**
     * connects eventual nearby Cabins to the AlienModule
     * @param grid the grid in which the AlienModule is located
     */
    public void connectToNearbyCabins(ShipGrid grid) {
        //NORTH CHECK
        try {
            if(grid.notAdjacentToNorthBorder(this)) {
                Optional<ShipComponent> adjacent = grid.getNorthComponent(this);
                if (adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.HUMAN)) {
                    Cabin cabin = (Cabin) adjacent.get();
                    connectCabin(cabin);
                    cabin.connectAlienModule(this);
                }
            }
        } catch (OutOfBoundException e) {
            System.out.println(e.getMessage());
        }

        //WEST CHECK
        try {
            if(grid.notAdjacentToWestBorder(this)) {
                Optional<ShipComponent> adjacent = grid.getWestComponent(this);
                if (adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.HUMAN)) {
                    Cabin cabin = (Cabin) adjacent.get();
                    connectCabin(cabin);
                    cabin.connectAlienModule(this);
                }
            }
        } catch (OutOfBoundException e) {
            System.out.println(e.getMessage());
        }

        //EAST CHECK
        try {
            if(grid.notAdjacentToEastBorder(this)) {
                Optional<ShipComponent> adjacent = grid.getEastComponent(this);
                if (adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.HUMAN)) {
                    Cabin cabin = (Cabin) adjacent.get();
                    connectCabin(cabin);
                    cabin.connectAlienModule(this);
                }
            }
        } catch (OutOfBoundException e) {
            System.out.println(e.getMessage());
        }

        //SOUTH CHECK
        try {
            if(grid.notAdjacentToSouthBorder(this)) {
                Optional<ShipComponent> adjacent = grid.getSouthComponent(this);
                if (adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.HUMAN)) {
                    Cabin cabin = (Cabin) adjacent.get();
                    connectCabin(cabin);
                    cabin.connectAlienModule(this);
                }
            }
        } catch (OutOfBoundException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Connects a specific Cabin to the AlienModule.
     * If the Cabin is already connected, it throws an error line.
     * @param cabin the Cabin to be connected
     * @throws AlreadyPresentException if the Cabin is already connected to the AlienModule
     * @throws CollectionSizeLimitExceeded if there are already 4 Cabins connected
     */
    public void connectCabin(Cabin cabin) throws AlreadyPresentException, CollectionSizeLimitExceeded {
        if(connectedCabins.size() < 4) {
            if (connectedCabins.contains(cabin)) {
                connectedCabins.addFirst(cabin);
            } else {
                throw new AlreadyPresentException("The cabin is already connected");
            }
        } else {
            throw new CollectionSizeLimitExceeded("Max number of cabins (4) already connected");
        }
    }

    /**
     * Gives info on what is the color of the AlienModule.
     * @return the color of the AlienModule, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }

    /**
     * Disconnects a specific Cabin if it is connected to the AlienModule.
     * If the Cabin is not found, it throws an error line.
     * @param cabin the Cabin to be disconnected
     * @throws NoSuchElementException if the Cabin to be disconnected is not found connected to the AlienModule
     */
    public void disconnectCabin(Cabin cabin) throws NoSuchElementException {
        boolean cabinRemoved = connectedCabins.remove(cabin);

        if(!cabinRemoved) {
            throw new NoSuchElementException("The cabin not found connected to this AlienModule");
        }
    }

    /**
     * This method removes every reference to the AlienModule that connected Cabins may have.
     */
    public void removeFromCabins() {
        for(Cabin connectedCabin: connectedCabins) {
            connectedCabin.disconnectAlienModule(this);
        }
    }

    /**
     * Gives access to a copy of the LinkedList of Cabins connected to the AlienModule.
     * If there are no Cabins connected, it returns a null pointer.
     * @return a copy of LinkedList of Cabins connected to the AlienModule (or a null pointer, in case of no Cabins connected)
     */
    public LinkedList<Cabin> getConnectedCabins() {
        try {
            return new LinkedList<>(connectedCabins);
        } catch (NullPointerException e) {
            return null;
        }
    }
}