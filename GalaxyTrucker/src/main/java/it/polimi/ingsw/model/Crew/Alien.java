package it.polimi.ingsw.model.Crew;

import java.io.Serial;
import java.io.Serializable;

/**
 * JAVADOC CHECKED(temp note)
 * Alien class. An instance of this class represents an Alien CrewMember of a ship.
 *
 * @author Daniele Panza
 */
public class Alien extends CrewMember implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private AlienColor color;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     *
     * @param color defines what is the color of the Alien
     */
    public Alien(AlienColor color) {
        alien = true;
        this.color = color;
    }

    /**
     * Class constructor.
     */
    public Alien() {
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gives info on what is the color of the Alien.
     *
     * @return the color of the Alien, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }

//*================================SETTERS AREA==================================*/
    public void setColor(AlienColor color) {
        this.color = color;
    }

}
