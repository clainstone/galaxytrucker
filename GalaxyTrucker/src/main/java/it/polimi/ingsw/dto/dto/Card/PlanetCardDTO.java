package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Card.PlanetCard;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class PlanetCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Planet> planets;

/*================================CONSTRUCTORS AREA==================================*/
    public PlanetCardDTO() {
    }

/*================================GETTERS AREA==================================*/
    public ArrayList<Planet> getPlanets() {
        return planets;
    }

    public int getNumOfPlanets() {
        return planets != null ? planets.size() : 0;
    }

//*================================SETTERS AREA==================================*/
    public void setPlanets(ArrayList<Planet> planets) {
        this.planets = planets;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a PlanetCard instance from this DTO.
     * Populates it and sets the planets configuration.
     *
     * @return a new PlanetCard
     */
    public Card getEntity() {
        PlanetCard card = new PlanetCard();
        super.populateEntity(card);
        card.setPlanets(this.planets);
        return card;
    }

    public PlanetCardDTO clone() {
        PlanetCardDTO card = (PlanetCardDTO) super.clone();
        card.planets = new ArrayList<>(this.planets);
        return card;
    }
}