package it.polimi.ingsw.model.others;

/**
 * JAVADOC CHECKED(temp note)
 * CrewMember class. An instance of this class represents a CrewMember of a ship.
 * @author Daniele Panza
 */
public class CrewMember {
    private boolean alien;

    /**
     * Class constructor.
     * @param isAlien defines whether the CrewMember to be instantiated is an alien or not
     */
    public CrewMember(boolean isAlien) {
        this.alien = isAlien;
    }

    /**
     * Class constructor.
     */
    public CrewMember() {}

    /**
     * Gives info on whether the CrewMember is an alien or not.
     * @return the answer to the question "is this CrewMember an alien?" as a boolean
     */
    public boolean getAlien() {
        return alien;
    }
}
