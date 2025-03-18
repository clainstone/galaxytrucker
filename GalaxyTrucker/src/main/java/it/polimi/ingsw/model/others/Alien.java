package it.polimi.ingsw.model.others;

/**
 * Alien class. An instance of this class represents an Alien CrewMember of a ship.
 * @author Daniele Panza
 */
public class Alien extends CrewMember {
    private final AlienColor color;

    /**
     * Class constructor.
     * The isAlien argument is expected to be TRUE.
     * @param isAlien defines whether the CrewMember to be instantiated is an alien or not
     * @param color defines what is the color of the Alien
     */
    protected Alien(Boolean isAlien, AlienColor color) {
        super(isAlien); //potrei controllare prima se sia TRUE, e in caso sia FALSE, lanciare un'eccezione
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
