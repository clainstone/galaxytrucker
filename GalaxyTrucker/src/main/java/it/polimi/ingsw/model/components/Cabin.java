package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Player.RocketColor;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * JAVADOC CHECKED(temp note)
 * Cabin class. An instance of this class represents a Cabin, a component of the ship which boards CrewMembers.
 *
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

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     */
    public Cabin() {
    }

    /**
     * class constructor
     *
     * @param north     North side of the component
     * @param south     South side of the component
     * @param east      East side of the component
     * @param west      West side of the component
     * @param isStarter check if the cabin is the one on the 7 7 coordinates
     */
    public Cabin(Side north, Side south, Side east, Side west, boolean isStarter) {
        super(north, south, east, west);
        this.isStarter = isStarter;
        crewMembers = new LinkedList<>();
        connectedAlienModules = new LinkedList<>();
        super.setLoadType(LoadType.HUMAN);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Adds a specific CrewMember to the Cabin.
     * If the cabin is already full, it does not add the new CrewMember, and instead throws an error line.
     *
     * @param member CrewMember to be added
     * @throws CollectionSizeLimitExceeded if the Cabin is already full
     */
    public void addCrewMember(CrewMember member) throws CollectionSizeLimitExceeded {
        if (crewMembers == null) crewMembers = new LinkedList<>();
        if (!isFull()) crewMembers.addFirst(member);
        else {
            if (crewMembers.getFirst().isAlien())
                throw new CollectionSizeLimitExceeded("Max number of CrewMembers (1 Alien) already present on board");
            else throw new CollectionSizeLimitExceeded("Max number of CrewMembers (2 Humans) already present on board");
        }
    }

    /**
     * Removes a CrewMember from the Cabin.
     * It does not matter which specific CrewMember is removed, since there can't be more than one type of CrewMember on board at a specific time.
     *
     * @throws NotFoundException if there are no CrewMembers to be removed
     */
    public CrewMember removeCrewMember() throws NotFoundException {
        if (crewMembers == null) throw new NotFoundException("No CrewMembers found in this cabin");
        try {
            return crewMembers.removeFirst();
        } catch (NoSuchElementException e) {
            throw new NotFoundException("No CrewMembers found in this cabin");
        }
    }

    /**
     * Ensures that the Cabin is sufficiently prepared with the appropriate number of CrewMembers.
     * If the list of crew members is not empty and the first crew member is an alien, the method does nothing.
     * Otherwise, it clears the existing crew member list and adds two new CrewMember instances to it.
     */
    public void fullFill() {
        if (crewMembers != null && !crewMembers.isEmpty() && crewMembers.getFirst().isAlien()) return;
        else {
            crewMembers.clear();
            crewMembers.addFirst(new CrewMember());
            crewMembers.addFirst(new CrewMember());
        }
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gives info on whether the Cabin is the starter Cabin.
     *
     * @return the answer to the question "is this the starter cabin?" as a boolean
     */
    public boolean getIsStarter() {
        return isStarter;
    }

    /**
     * Gives access to the LinkedList of CrewMembers that are on board of the Cabin.
     *
     * @return a LinkedList of CrewMembers currently on board
     */
    public LinkedList<CrewMember> getCrewMembers() {
        return crewMembers;
    }

    /**
     * Retrieves the number of human crew members currently on board the cabin.
     *
     * @return the total number of human crew members.
     */
    @JsonIgnore
    public int getNumOfHumans() {
        if (crewMembers == null) return 0;
        if (crewMembers.isEmpty() || crewMembers.getFirst().isAlien()) return 0;
        else return crewMembers.size();
    }

    /**
     * Checks if the cabin can hold any extra CrewMembers.
     *
     * @return the answer to the question "Is this cabin full?" as a boolean
     */
    @JsonIgnore
    public boolean isFull() {
        if (crewMembers == null) return false;
        if (crewMembers.isEmpty()) return false;
        return crewMembers.getFirst().isAlien() || crewMembers.size() >= 2;
    }

    /**
     * Determines whether the cabin currently has no CrewMembers on board.
     *
     * @return true if the list of CrewMembers is empty, false otherwise.
     */
    @JsonIgnore
    public boolean isEmpty() {
        if (crewMembers == null) return true;
        return crewMembers.isEmpty();
    }

    /**
     * Returns the color of the starter cabin.
     *
     * @return returns the color of the starter cabin, otherwise null if the cabin is not a start one.
     */
    public RocketColor getStarterColor() {
        return starterColor;
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of the starter rocket color
     *
     * @param starterColor
     */
    public void setStarterColor(RocketColor starterColor) {
        this.starterColor = starterColor;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public Cabin clone() {
        Cabin clone = (Cabin) super.clone();
        clone.isStarter = this.isStarter;
        if (this.crewMembers != null) clone.crewMembers = new LinkedList<>(this.crewMembers);
        if (this.connectedAlienModules != null)
            clone.connectedAlienModules = new LinkedList<>(this.connectedAlienModules);
        return clone;
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}
