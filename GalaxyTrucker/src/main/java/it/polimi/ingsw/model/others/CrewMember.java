package it.polimi.ingsw.model.others;

/**
 * CrewMember class. An instance of this class represents a CrewMember of a ship.
 * @author Daniele Panza
 */
public class CrewMember {
    private final Boolean alien;

    /**
     * Class constructor.
     * @param isAlien defines whether the CrewMember to be instantiated is an alien or not
     */
    protected CrewMember(Boolean isAlien) {
        this.alien = isAlien;
    }

    /**
     * Gives info on whether the CrewMember is an alien or not.
     * @return the answer to the question "is this CrewMember an alien?" as a Boolean
     */
    public Boolean isAlien() {
        return alien;
    }
}
