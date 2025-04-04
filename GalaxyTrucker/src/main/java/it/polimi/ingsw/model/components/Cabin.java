package it.polimi.ingsw.model.components;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import javax.naming.SizeLimitExceededException;

import it.polimi.ingsw.model.others.Alien;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;

/**
 * Cabin class. An instance of this class represents a Cabin, a component of the ship which boards CrewMembers.
 * @author Daniele Panza
 */
public class Cabin extends ShipComponent{
    private final boolean isStarter;
    private LinkedList<CrewMember> crewMembers;
    private LinkedList<AlienModule> connectedAlienModules;

    /**
     * Class constructor.
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     * @param isStarter indicates whether the Cabin is the starter cabin or not
     */
    public Cabin(Side north, Side south, Side east, Side west, boolean isStarter) {
        super(north, south, east, west);
        this.isStarter = isStarter;
        this.crewMembers = new LinkedList<>();
        this.connectedAlienModules = new LinkedList<>();
        super.setLoadType(LoadType.HUMAN);
    }

    /**
     * Connects an AlienModule to the Cabin.
     * @param module the AlienModule to be connected
     */
    public void connectAlienModule(AlienModule module) {
        connectedAlienModules.addFirst(module);
    }

    /**
     * Disconnects an AlienModule if it is attached to the Cabin.
     * When this method succeeds, it also checks if the Cabin is still habitable by the type of CrewMembers that are on board.
     * If the Cabin is not habitable anymore, this method also proceeds with removing the CrewMembers on board.
     * If the module is not found, it prints an error line.
     * @param module the AlienModule to be disconnected
     */
    public void disconnectAlienModule(AlienModule module) {
        try{
            boolean moduleRemoved = connectedAlienModules.remove(module);

            if(moduleRemoved) {
                boolean isHabitable = habitability();
                if(!isHabitable) {
                    crewMembers.clear();
                }
            } else {
                throw new NoSuchElementException("AlienModule not found connected to this cabin");
            }
        } catch(NoSuchElementException e) {
            System.err.println("AlienModuleDisconnection error: " + e.getMessage());
        }
    }

    /**
     * Adds a specific CrewMember to the Cabin.
     * If the cabin is already full, it does not add the new CrewMember, and instead prints an error line.
     * @param member CrewMember to be added
     */
    public void addCrewMember(CrewMember member) {
        try{
            boolean hasFreeSpace = isFull();

            if(hasFreeSpace) {
                crewMembers.addFirst(member);
            } else {
                throw new SizeLimitExceededException("Max number of CrewMembers already present on board");
            }
        } catch(SizeLimitExceededException e) {
            System.err.println("CrewMembers size exceeded: " + e.getMessage());
        }
    }

    /**
     * Checks if the cabin can hold any extra CrewMembers.
     * @return the answer to the question "Is this cabin full?" as a boolean
     */
    private boolean isFull() {
        if(crewMembers.isEmpty()) {
            return false;
        }

        if(crewMembers.getFirst().isAlien()) {
            return true;
        } else {
            if(crewMembers.size() == 2) {
                return true;
            }
            return false;
        }
    }

    /**
     * Removes a CrewMember from the Cabin.
     * It does not matter which specific CrewMember is removed, since there can't be more than one type of CrewMember on board at a specific time.
     * If there are no CrewMembers on board, it prints an error line.
     */
    public void removeCrewMember() {
        try{
            crewMembers.removeFirst();
        } catch(NoSuchElementException e) {
            System.err.println("No CrewMembers found in this cabin");
        }
    }

    /**
     * Gives access to a copy of the List of CrewMembers that are on board of the Cabin.
     * If there are no CrewMembers on board, it returns a null pointer.
     * @return a copy of List of CrewMembers currently on board (or a null pointer, in case of no CrewMembers on board)
     */
    public List<CrewMember> getCrewMembers() {
        try {
            return new LinkedList<>(crewMembers);
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Checks if the Cabin is habitable by the type of CrewMembers that are on board.
     * @return the answer to the question "is this Cabin habitable by the current crew?" as a boolean
     */
    public boolean habitability() {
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
     * This method removes every reference to the Cabin that connected AlienModules may have.
     */
    public void removeFromModules() {
        for(AlienModule connectedAlienModule : connectedAlienModules) {
            connectedAlienModule.disconnectCabin(this);
        }
    }

    /**
     * Gives access to a copy of the List of AlienModules connected to the Cabin.
     * If there are no AlienModules connected, it returns a null pointer.
     * @return a copy of List of AlienModules connected to the Cabin (or a null pointer, in case of no AlienModules connected)
     */
    public List<AlienModule> getModules() {
        try {
            return new LinkedList<>(connectedAlienModules);
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Getter of the isStarter attribute
     * @return true if this is the starter cabin
     */
    public boolean getIsStarter() {
        return isStarter;
    }
}
