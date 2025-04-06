package it.polimi.ingsw.model.card;



import it.polimi.ingsw.controller.Visitor;

import java.util.ArrayList;
import java.util.Optional;

/**
 * @author Alessandro Palliccia
 */
public class PlanetCard extends AttributeCards {
    private ArrayList<Planet> planets;
    private int numOfPlanets;
    /*public PlanetCard(String id, String name,CardLevel level, boolean trial, Integer lostDays, Integer gainedCredits, Integer lostCrewMembers,
                      Integer requiredCannonStrength, Integer requireCrewMembers,
                      Integer lostGoods,ArrayList<Planet> planets) {
        super(id, name,level, trial,lostDays, gainedCredits, lostCrewMembers,
                requiredCannonStrength, requireCrewMembers, lostGoods);
        this.planets = new ArrayList<>(planets);
        numOfPlanets = planets.size();
    }*/

    public ArrayList<Planet> getPlanets() {
        return planets;
    }
    public void setPlanets(ArrayList<Planet> planets) {
        this.planets = planets;
    }
    public int getNumOfPlanets() {
        return numOfPlanets;
    }

    @Override
    public void accept(Visitor visitor){
        visitor.visit(this);
    }
}
