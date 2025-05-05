package it.polimi.ingsw.model.components;

import java.io.Serializable;
import java.util.*;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;

/**
 * JAVADOC CHECKED(temp note)
 * Cabin class. An instance of this class represents a Cabin, a component of the ship which boards CrewMembers.
 * @author Daniele Panza
 */
public class Cabin extends ShipComponent implements Serializable {
    private boolean isStarter;
    private LinkedList<CrewMember> crewMembers;
    private LinkedList<AlienModule> connectedAlienModules;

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

    /**
     * Gives info on whether the Cabin is the starter Cabin.
     * @return the answer to the question "is this the starter cabin?" as a boolean
     */
    public boolean getIsStarter() {return isStarter;}

    /**
     * Disconnects a specific AlienModule if it is attached to the Cabin.
     * When this method succeeds, it also checks if the Cabin is still habitable by the type of CrewMembers that are on board.
     * If the Cabin is not habitable anymore, this method also proceeds with removing the CrewMembers on board.
     * If the module is not found, it throws an error line.
     * @param module the AlienModule to be disconnected
     * @throws NoSuchElementException if the AlienModule to be disconnected is not found connected to the Cabin
     */
    public void disconnectAlienModule(AlienModule module) throws NoSuchElementException {
        boolean moduleRemoved = connectedAlienModules.remove(module);

        if(moduleRemoved) {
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
        boolean hasFreeSpace = !isFull();
        if(crewMembers==null) crewMembers = new LinkedList<>();
        if(hasFreeSpace) {
            crewMembers.addFirst(member);
        } else {
            if(crewMembers.getFirst().isAlien()) {
                throw new CollectionSizeLimitExceeded("Max number of CrewMembers (1 Alien) already present on board");
            } else {
                throw new CollectionSizeLimitExceeded("Max number of CrewMembers (2 Humans) already present on board");
            }
        }
    }
    /**
     * Removes a CrewMember from the Cabin.
     * It does not matter which specific CrewMember is removed, since there can't be more than one type of CrewMember on board at a specific time.
     * If there are no CrewMembers on board, it throws an error line.
     * @throws NoSuchElementException if there are no CrewMembers to be removed
     */
    public void removeCrewMember() throws NoSuchElementException {
        try{
            crewMembers.removeFirst();
        } catch(NoSuchElementException e) {
            throw new NoSuchElementException("No CrewMembers found in this cabin");
        }
    }

    /**
     * Checks if the cabin can hold any extra CrewMembers.
     * @return the answer to the question "Is this cabin full?" as a boolean
     */
    private boolean isFull() {
        if(crewMembers.isEmpty()) return false;
        return crewMembers.getFirst().isAlien() || crewMembers.size() >= 2;
    }
    /**
     * Checks if the Cabin is habitable by the type of CrewMembers that are on board.
     * @return the answer to the question "is this Cabin habitable by the current crew?" as a boolean
     */
    private boolean habitability() {
        if(crewMembers.isEmpty()) {
            return true;
        }

        if(crewMembers.getFirst().isAlien()) {
            Alien memberToBeChecked = (Alien) crewMembers.getFirst();
            AlienColor crewColor = memberToBeChecked.getColor();
            for (AlienModule connectedAlienModule : connectedAlienModules) {
                if (connectedAlienModule.getColor() == crewColor) {
                    return true;
                }
            }
            return false;
        } else {
            return true;
        }
    }

    /**
     * Gives access to the LinkedList of AlienModules connected to the Cabin.
     * @return a LinkedList of AlienModules connected to the Cabin
     */
    public LinkedList<AlienModule> getModules() {
        return connectedAlienModules;
    }
    /**
     * This method removes every reference to the Cabin that connected AlienModules may have.
     */
    public void removeFromModules() {
        for(AlienModule connectedAlienModule : connectedAlienModules) {
            connectedAlienModule.disconnectCabin(this);
        }
    }

    /**
     * Connects eventual nearby AlienModules to the Cabin.
     * @param grid the grid in which the Cabin is located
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

    public boolean isPurpleCabinPresent(){
        for(AlienModule alienModule : connectedAlienModules) {
            if(alienModule.getColor() == AlienColor.PURPLE) {
                return true;
            }
        }
        return false;
    }

    public boolean isBrownCabinPresent(){
        for(AlienModule alienModule : connectedAlienModules) {
            if(alienModule.getColor() == AlienColor.BROWN) {
                return true;
            }
        }
        return false;
    }

    public boolean isCertainModulePresent(AlienColor alienColor){
        if(alienColor.equals(AlienColor.BROWN)) return isBrownCabinPresent();
        else return isPurpleCabinPresent();
    }


}
