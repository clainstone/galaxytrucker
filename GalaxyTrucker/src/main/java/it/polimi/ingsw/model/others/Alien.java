package it.polimi.ingsw.model.others;

/**
 * Alien class. An instance of this class represents an Alien CrewMember of a ship.
 * @author Daniele Panza
 */
public class Alien extends CrewMember {
    private final AlienColor color;

    /**
     * Class constructor.
     * @param color defines what is the color of the Alien
     */
    public Alien(AlienColor color) {
        super(true);
        this.color = color;
    }

    /**
     * Gives info on what is the color of the Alien.
     * @return the color of the Alien, as an AlienColor enum
     */
    public AlienColor getColor() {
        return color;
    }
}
