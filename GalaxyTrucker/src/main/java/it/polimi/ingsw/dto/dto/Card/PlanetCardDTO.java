package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Card.PlanetCard;

import java.io.Serializable;
import java.util.ArrayList;

public class PlanetCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    private ArrayList<Planet> planets;

    public PlanetCardDTO() {}

    public void setPlanets(ArrayList<Planet> planets) {
        this.planets = planets;
    }

    public ArrayList<Planet> getPlanets() {
        return planets;
    }

    public int getNumOfPlanets() {
        return planets != null ? planets.size() : 0;
    }

    public Card toEntity(){
        PlanetCard card = new PlanetCard();
        super.toEntity(card);
        card.setPlanets(this.planets);
        return card;
    }

    public PlanetCardDTO clone() {
        PlanetCardDTO card = (PlanetCardDTO) super.clone();
        card.planets = new ArrayList<>(this.planets);
        return card;
    }
}