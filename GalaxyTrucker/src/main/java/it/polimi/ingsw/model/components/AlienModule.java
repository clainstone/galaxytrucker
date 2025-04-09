package it.polimi.ingsw.model.components;

import it.polimi.ingsw.model.others.AlienColor;

import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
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
     * Void constructor used to deserialize from a json file using Jackson library
     */
    public AlienModule(){}
    /**
     * Connects a Cabin to the AlienModule.
     * @param cabin the Cabin to be connected
     */
    public void connectCabin(Cabin cabin) {
        connectedCabins.addFirst(cabin);
    }

    /**
     * Gives info on what is the color of the AlienModule.
     * @return the color of the AlienModule, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }
    public void setAlienColor(AlienColor color) {
        this.color = color;
    }
    /**
     * Disconnects a Cabin if it is connected to the AlienModule.
     * If the Cabin is not found, it prints an error line.
     * @param cabin the Cabin to be disconnected
     */
    public void disconnectCabin(Cabin cabin) {
        try{
            boolean cabinRemoved = connectedCabins.remove(cabin);

            if(!cabinRemoved) {
                throw new NoSuchElementException("Cabin not found connected to this AlienModule");
            }
        } catch(NoSuchElementException e) {
            System.err.println("CabinDisconnection error: " + e.getMessage());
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

}