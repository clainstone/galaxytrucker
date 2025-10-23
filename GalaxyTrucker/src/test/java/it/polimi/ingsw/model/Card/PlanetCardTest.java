package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.PlanetCardDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class PlanetCardTest {
    private PlanetCard planetCard;

/*================================PUBBLIC METHODS AREA==================================*/
    @BeforeEach
    public void setUp() {
        planetCard = new PlanetCard();
    }

    /**
     * Test setter and getter for planets list and number of planets.
     */
    @Test
    public void planetCardTest() {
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

    /**
     * Test that accept(CardVisitor) calls visit(this).
     */
    @Test
    void testAcceptCardVisitor() {
        CardVisitor visitor = mock(CardVisitor.class);
        planetCard.accept(visitor);
        verify(visitor).visit(planetCard);
    }

    /**
     * Test that accept(AttributeExtractorVisitor) calls visit(this).
     */
    @Test
    void testAcceptAttributeExtractorVisitor() {
        AttributeExtractorVisitor visitor = mock(AttributeExtractorVisitor.class);
        planetCard.accept(visitor);
        verify(visitor).visit(planetCard);
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        planetCard.accept(visitor);
        verify(visitor).visit(planetCard);
    }

    /**
     * Test getDTO().
     */
    @Test
    void testGetDTO() {
        planetCard.setName("testName");
        ArrayList<Planet> planets = new ArrayList<>();
        Planet p = new Planet();
        planets.add(p);
        planetCard.setPlanets(planets);

        CardDTO baseDto = planetCard.getDTO();
        PlanetCardDTO dto = (PlanetCardDTO) baseDto;

        assertEquals("testName", dto.getName());
        assertNotNull(dto.getPlanets());
        assertEquals(1, dto.getPlanets().size());
        assertEquals(p, dto.getPlanets().getFirst());
    }
}
