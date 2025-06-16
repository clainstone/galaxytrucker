package it.polimi.ingsw.model.Crew;

import java.io.Serial;
import java.io.Serializable;

/**
 * JAVADOC CHECKED(temp note)
 * CrewMember class. A concrete instance of this class represents a CrewMember of a ship.
 * @author Daniele Panza
 */
public class CrewMember implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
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
