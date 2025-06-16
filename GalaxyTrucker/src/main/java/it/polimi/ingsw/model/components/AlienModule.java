package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.client.tui.PrintVisitor;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JAVADOC CHECKED(temp note)
 * AlienModule class. An instance of this class represents an AlienModule, a component of the ship which makes cabins habitable by aliens. Prova
 * @author Daniele Panza
 */
@JsonIgnoreProperties({"connectedCabins"})
public class AlienModule extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private AlienColor color;
    private transient LinkedList<Cabin> connectedCabins;

    /**
     * Class constructor.
     */
    public AlienModule(){}
    public AlienModule(Side north, Side south, Side east, Side west, AlienColor color) {
        super(north, south, east, west);
        this.color = color;
        connectedCabins = new LinkedList<>();
        super.setLoadType(LoadType.ALIEN);
    }

    @Override
    public AlienModule clone(){
        AlienModule clone = (AlienModule) super.clone();
        clone.color = this.color;
        return clone;
    }

    /**
     * Gives info on what is the color of the AlienModule.
     * @return the color of the AlienModule, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }
    public void setColor(AlienColor color) {
        this.color = color;
    }

    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    /*All of these methods are deprecated because are unused*/
    /**
     * Gives access to the LinkedList of Cabins connected to the AlienModule.
     * @return a LinkedList of Cabins connected to the AlienModule
     * @deprecated
     */
    public LinkedList<Cabin> getConnectedCabins() {
        return connectedCabins;
    }
    /**
     * Connects a specific Cabin to the AlienModule.
     * If the Cabin is already connected, it throws an error line.
     * @param cabin the Cabin to be connected
     * @throws AlreadyPresentException if the Cabin is already connected to the AlienModule
     * @throws CollectionSizeLimitExceeded if there are already 4 Cabins connected
     * @deprecated
     */
    public void connectCabin(Cabin cabin) throws AlreadyPresentException, CollectionSizeLimitExceeded {
        int numMaxConnectedCabins = 4;

        if(connectedCabins.size() < numMaxConnectedCabins) {
            if (!connectedCabins.contains(cabin)) {
                connectedCabins.addFirst(cabin);
            } else {
                throw new AlreadyPresentException("The cabin is already connected");
            }
        } else {
            throw new CollectionSizeLimitExceeded("Max number of cabins (4) already connected");
        }
    }
    /**
     * Disconnects a specific Cabin if it is connected to the AlienModule.
     * If the Cabin is not found, it throws an error line.
     * @param cabin the Cabin to be disconnected
     * @throws NoSuchElementException if the Cabin to be disconnected is not found connected to the AlienModule
     * @deprecated
     */
    public void disconnectCabin(Cabin cabin) throws NoSuchElementException {
        boolean cabinRemoved = connectedCabins.remove(cabin);

        if(!cabinRemoved) {
            throw new NoSuchElementException("The cabin not found connected to this AlienModule");
        }
    }
    /**
     * This method removes every reference to the AlienModule that connected Cabins may have.
     * @deprecated
     */
    public void removeFromCabins() {
        for(Cabin connectedCabin: connectedCabins) {
            connectedCabin.disconnectAlienModule(this);
        }
    }
    /**
     * connects eventual nearby Cabins to the AlienModule
     * @param grid the grid in which the AlienModule is located
     * @deprecated
     */
    public void connectToNearbyCabins(ShipGrid grid) {
        try {
            if(grid.notAdjacentToNorthBorder(this)) {
                tryConnect(grid.getNorthComponent(this));
            }
            if(grid.notAdjacentToSouthBorder(this)) {
                tryConnect(grid.getSouthComponent(this));
            }
            if(grid.notAdjacentToEastBorder(this)) {
                tryConnect(grid.getEastComponent(this));
            }
            if(grid.notAdjacentToWestBorder(this)) {
                tryConnect(grid.getWestComponent(this));
            }
        } catch (OutOfBoundException e) {
            System.out.println(e.getMessage());
        }
    }
    /**
     * @deprecated
     */
    private void tryConnect(Optional<ShipComponent> adjacent) {
        if(adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.HUMAN)) {
            try{
                Cabin cabin = (Cabin) adjacent.get();
                connectCabin(cabin);
                cabin.connectAlienModule(this);
            } catch (AlreadyPresentException | CollectionSizeLimitExceeded e) {
                    System.out.println(e.getMessage());
            }
        }
    }
}