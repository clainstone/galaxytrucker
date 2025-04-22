package it.polimi.ingsw.model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */

public class PlanetCardTest {
    private PlanetCard planetCard;

    @BeforeEach
    public void setUp() {
        planetCard = new PlanetCard();
    }

    @Test
    public void planetCardTest(){
        ArrayList<Planet> planets = new ArrayList<>();

        planets.add(new Planet());
        planets.add(new Planet());
        planets.add(new Planet());
        planets.add(new Planet());

        planetCard.setPlanets(planets);
        assertFalse(planetCard.getPlanets().isEmpty());
        assertEquals(4, planetCard.getNumOfPlanets());
        assertEquals(planetCard.getPlanets().size(), planets.size());
    }

}
