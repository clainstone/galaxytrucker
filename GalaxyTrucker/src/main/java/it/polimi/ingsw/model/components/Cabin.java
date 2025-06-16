package it.polimi.ingsw.model.components;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.client.tui.PrintVisitor;

/**
 * JAVADOC CHECKED(temp note)
 * Cabin class. An instance of this class represents a Cabin, a component of the ship which boards CrewMembers.
 * @author Daniele Panza
 */
@JsonIgnoreProperties({"connectedAlienModules"})
public class Cabin extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private boolean isStarter;
    private RocketColor starterColor;
    private LinkedList<CrewMember> crewMembers;
    private transient LinkedList<AlienModule> connectedAlienModules;

    /**
     * Class constructor.
     */
    public Cabin() {}
    public Cabin(Side north, Side south, Side east, Side west, boolean isStarter) {
        super(north, south, east, west);
        this.isStarter = isStarter;
        crewMembers = new LinkedList<>();
        connectedAlienModules = new LinkedList<>();
        super.setLoadType(LoadType.HUMAN);
    }

    @Override
    public Cabin clone(){
        Cabin clone = (Cabin) super.clone();
        clone.isStarter = this.isStarter;
        if(this.crewMembers!=null) clone.crewMembers = new LinkedList<>(this.crewMembers);
        if(this.connectedAlienModules!=null) clone.connectedAlienModules = new LinkedList<>(this.connectedAlienModules);
        return clone;
    }

    /**
     * Gives info on whether the Cabin is the starter Cabin.
     * @return the answer to the question "is this the starter cabin?" as a boolean
     */
    public boolean getIsStarter() {
        return isStarter;
    }
    /**
     * Disconnects a specific AlienModule if it is attached to the Cabin.
     * When this method succeeds, it also checks if the Cabin is still habitable by the type of CrewMembers that are on board.
     * If the Cabin is not habitable anymore, this method also proceeds with removing the CrewMembers on board.
     * If the module is not found, it throws an error line.
     * @param module the AlienModule to be disconnected
     * @throws NoSuchElementException if the AlienModule to be disconnected is not found connected to the Cabin
     * @deprecated
     */
    public void disconnectAlienModule(AlienModule module) throws NoSuchElementException {
        if(connectedAlienModules.remove(module)) {
            boolean isHabitable = habitability();
            if(!isHabitable) {
                crewMembers.clear();
            }
        } else {
            throw new NoSuchElementException("The alien module was not found connected to this cabin");
        }
    }

    /**
     * Gives access to the LinkedList of CrewMembers that are on board of the Cabin.
     * @return a LinkedList of CrewMembers currently on board
     */
    public LinkedList<CrewMember> getCrewMembers() {
        return crewMembers;
    }
    /**
     * Adds a specific CrewMember to the Cabin.
     * If the cabin is already full, it does not add the new CrewMember, and instead throws an error line.
     * @param member CrewMember to be added
     * @throws CollectionSizeLimitExceeded if the Cabin is already full
     */
    public void addCrewMember(CrewMember member) throws CollectionSizeLimitExceeded {
        if(crewMembers == null) crewMembers = new LinkedList<>();
        if(!isFull()) crewMembers.addFirst(member);
        else {
            if(crewMembers.getFirst().isAlien()) throw new CollectionSizeLimitExceeded("Max number of CrewMembers (1 Alien) already present on board");
            else throw new CollectionSizeLimitExceeded("Max number of CrewMembers (2 Humans) already present on board");
        }
    }
    /**
     * Removes a CrewMember from the Cabin.
     * It does not matter which specific CrewMember is removed, since there can't be more than one type of CrewMember on board at a specific time.
     * @throws NotFoundException if there are no CrewMembers to be removed
     */
    public CrewMember removeCrewMember() throws NotFoundException {
        if(crewMembers == null) throw new NotFoundException("No CrewMembers found in this cabin");
        try {
           return crewMembers.removeFirst();
        } catch (NoSuchElementException e) {
            throw new NotFoundException("No CrewMembers found in this cabin");
        }
    }
    /**
     * Retrieves the number of human crew members currently on board the cabin.
     * @return the total number of human crew members.
     */
    @JsonIgnore
    public int getNumOfHumans(){
        if(crewMembers == null) return 0;
        if(crewMembers.isEmpty() || crewMembers.getFirst().isAlien()) return 0;
        else return crewMembers.size();
    }

    /**
     * Checks if the cabin can hold any extra CrewMembers.
     * @return the answer to the question "Is this cabin full?" as a boolean
     */
    @JsonIgnore
    public boolean isFull() {
        if(crewMembers == null) return false;
        if(crewMembers.isEmpty()) return false;
        return crewMembers.getFirst().isAlien() || crewMembers.size() >= 2;
    }
    /**
     * Checks if the Cabin is habitable by the type of CrewMembers that are on board.
     * @return the answer to the question "is this Cabin habitable by the current crew?" as a boolean
     */
    private boolean habitability() {
        if(crewMembers.isEmpty()) return true;

        if(!crewMembers.getFirst().isAlien()) return true;

        Alien alien = (Alien) crewMembers.getFirst();
        AlienColor color = alien.getColor();

        for (AlienModule module : connectedAlienModules) {
            if (module.getColor() == color) {
                return true;
            }
        }
        return false;
    }
    /**
     * Determines whether the cabin currently has no CrewMembers on board.
     * @return true if the list of CrewMembers is empty, false otherwise.
     */
    @JsonIgnore
    public boolean isEmpty() {
        if(crewMembers == null) return true;
        return crewMembers.isEmpty();
    }

    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    /* Deprecated methods because unused */
    /**
     * Connects eventual nearby AlienModules to the Cabin.
     * @param grid the grid in which the Cabin is located
     * @deprecated
     */
    public void connectToNearbyModules(ShipGrid grid) {
        //NORTH CHECK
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
     * Connects a specific AlienModule to the Cabin.
     * If the AlienModule is already connected, it throws an error line.
     * @param module the AlienModule to be connected
     * @throws AlreadyPresentException if the AlienModule is already connected to the Cabin
     * @throws CollectionSizeLimitExceeded if there are already 4 AlienModules connected
     * @deprecated
     */
    public void connectAlienModule(AlienModule module) throws AlreadyPresentException, CollectionSizeLimitExceeded {
        int numMaxConnectedAlienModules = 4;

        if(connectedAlienModules.size() < numMaxConnectedAlienModules) {
            if (!connectedAlienModules.contains(module)) {
                connectedAlienModules.addFirst(module);
            } else {
                throw new AlreadyPresentException("The alien module is already connected");
            }
        } else {
            throw new CollectionSizeLimitExceeded("Max number of modules (4) already connected");
        }
    }
    private void tryConnect(Optional<ShipComponent> adjacent) {
        if(adjacent.isPresent() && adjacent.get().getLoadType().equals(LoadType.ALIEN)) {
            try {
                AlienModule module = (AlienModule) adjacent.get();
                connectAlienModule(module);
                module.connectCabin(this);
            } catch (AlreadyPresentException | CollectionSizeLimitExceeded e) {
                System.out.println(e.getMessage());
            }
        }
    }
    /**
     * Gives access to the LinkedList of AlienModules connected to the Cabin.
     * @return a LinkedList of AlienModules connected to the Cabin
     * @deprecated
     */
    public LinkedList<AlienModule> getModules() {
        return connectedAlienModules;
    }

    /**
     * Returns the color of the starter cabin.
     * @return returns the color of the starter cabin, otherwise null if the cabin is not a start one.
     */
    public RocketColor getStarterColor() {
        return starterColor;
    }

    /**
     * Ensures that the Cabin is sufficiently prepared with the appropriate number of CrewMembers.
     * If the list of crew members is not empty and the first crew member is an alien, the method does nothing.
     * Otherwise, it clears the existing crew member list and adds two new CrewMember instances to it.
     */
    public void fullFill(){
        if(crewMembers != null && !crewMembers.isEmpty() && crewMembers.getFirst().isAlien()) return;
        else{
            crewMembers.clear();
            crewMembers.addFirst(new CrewMember());
            crewMembers.addFirst(new CrewMember());
        }
    }
}
