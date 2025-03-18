package it.polimi.ingsw.model.components;

import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import it.polimi.ingsw.model.others.Alien;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;

/**
 *
 * @author Daniele Panza
 */
public class Cabin extends ShipComponent{
    private final Boolean isStarter;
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
    public Cabin(Side north, Side south, Side east, Side west, Boolean isStarter) {
        super(north, south, east, west);
        this.isStarter = isStarter;
        this.crewMembers = new LinkedList<>();
        this.connectedAlienModules = new LinkedList<>();
        super.setLoadType(LoadType.HUMAN);
    }

    /**
     * Connects an AlienModule to this Cabin, by adding it to a List.
     * @param module the AlienModule to be connected
     */
    public void connectAlienModule(AlienModule module) {
        connectedAlienModules.addFirst(module);
    }

    /**
     * Disconnects an AlienModule if it is attached to this Cabin.
     * When this method succeeds, it also checks if this Cabin is still habitable by the type of CrewMembers that are on board.
     * If this Cabin is not habitable anymore, this method also proceeds with removing the CrewMembers on board.
     * If the module is not found, it prints an error line.
     * @param module the AlienModule to be disconnected
     */
    public void disconnectAlienModule(AlienModule module) {
        try{
            boolean temp = connectedAlienModules.remove(module);

            if(temp) {
                Boolean isAbitable = abitability();
                if(!isAbitable) {
                    crewMembers.clear();
                }
            } else {
                throw new NoSuchElementException("AlienModule not found in this cabin");
            }
        } catch(NoSuchElementException e) {
            System.err.println("AlienModuleDisconnection error: " + e.getMessage());
        }
    }

    /**
     *
     * @param member
     */
    public void addCrewMember(CrewMember member) {
        crewMembers.addFirst(member);
    }

    /**
     *
     */
    public void removeCrewMember() {
        try{
            crewMembers.removeFirst();
        } catch(NoSuchElementException e) {
            System.err.println("No CrewMembers found in this cabin");
        }
    }

    /**
     *
     * @return
     */
    public List<CrewMember> getCrewMembers() {
        try {
            List<CrewMember> crewMembersCopy = new LinkedList<>(crewMembers);
            return crewMembersCopy;
        } catch (NullPointerException e) {
            return null;
        }
    }

    private Boolean abitability() {
        if(crewMembers.isEmpty()) {
            return true;
        }

        if(crewMembers.getFirst().isAlien()) {
            CrewMember memberToBeChecked = crewMembers.getFirst();
            AlienColor colorToBeChecked = (Alien)memberToBeChecked.getColor(); //mi sa che va rivista la classe CrewMembers per includere questa funzione anche lì, e poi ridefinirla in Alien. Non ha molto senso però
        } else {
            return true;
        }

    }

    public void removeFromModules() {
        //for each?
    }


}
