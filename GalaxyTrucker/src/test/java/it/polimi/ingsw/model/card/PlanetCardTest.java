package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.Visitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import java.util.ArrayList;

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

    @Test
    public void testAcceptVisitor() {
        TestVisitor visitor = new TestVisitor();
        planetCard.accept(visitor);
        assertTrue(visitor.visited);
    }

    //Temp Visitor for Testing

    public static class TestVisitor extends Visitor {
        boolean visited = false;

        public TestVisitor() {
            super(null);
        }

        @Override
        public void visit(PlanetCard card) {
            visited = true;
        }
    }
}
