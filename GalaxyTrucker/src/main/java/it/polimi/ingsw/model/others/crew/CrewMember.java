package it.polimi.ingsw.model.others.crew;

/**
 * JAVADOC CHECKED(temp note)
 * CrewMember class. A concrete instance of this class represents a CrewMember of a ship.
 * @author Daniele Panza
 */
public abstract class CrewMember {
    protected boolean alien;

    /**
     * Gives info on whether the CrewMember is an alien or not.
     * @return the answer to the question "is this CrewMember an alien?" as a boolean
     */
    public boolean getAlien() {
        return alien;
    }
}
