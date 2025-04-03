package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.command.Command;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class PlanetCard extends AttributeCards {
    private ArrayList<Planet> planets;
    private int numOfPlanets;
    public PlanetCard(CardLevel level, boolean trial,  String name, Optional<Integer> lostDays, Optional<Integer> gainedCredits, Optional<Integer> lostCrewMembers,
                      Optional<Integer> requiredCannonStrength, Optional<Integer> requireCrewMembers,
                      Optional<Integer> lostGoods,ArrayList<Planet> planets, String id) {
        super(level, trial,  name,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods, id);
        this.planets = new ArrayList<>(planets);
        numOfPlanets = planets.size();
    }

    public ArrayList<Planet> getPlanets() {
        return planets;
    }

    public int getNumOfPlanets() {
        return numOfPlanets;
    }
}
