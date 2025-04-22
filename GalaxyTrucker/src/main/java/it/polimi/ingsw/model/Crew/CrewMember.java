package it.polimi.ingsw.model.Crew;

/**
 * JAVADOC CHECKED(temp note)
 * CrewMember class. A concrete instance of this class represents a CrewMember of a ship.
 * @author Daniele Panza
 */
public class CrewMember {
    protected boolean alien;

    /**
     * Class constructor.
     */
    public CrewMember() {
    }

    /**
     * Gives info on whether the CrewMember is an alien or not.
     * @return the answer to the question "is this CrewMember an alien?" as a boolean
     */
    public boolean isAlien() {
        return alien;
    }
    public void setAlien(boolean alien) {
        this.alien = alien;
    }
}
