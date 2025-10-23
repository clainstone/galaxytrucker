package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.PlanetCardDTO;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class PlanetCard extends AttributeCards {
    private ArrayList<Planet> planets;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Empty Class constructor
     */
    public PlanetCard() {
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter of Planets.
     *
     * @return planets
     */
    public ArrayList<Planet> getPlanets() {
        return planets;
    }

    /**
     * getter of Num of planets
     *
     * @return planets.size()
     */
    public int getNumOfPlanets() {
        return planets.size();
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of Planets.
     *
     * @param planets
     */
    public void setPlanets(ArrayList<Planet> planets) {
        this.planets = planets;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * accept method for the visitor pattern for the cardVisitor.
     *
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the attributeExtractorVisitor.
     *
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {
        attributeExtractorVisitor.visit(this);
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    /**
     * getter of DTO after setting the planets.
     *
     * @return dto
     */
    public CardDTO getDTO() {
        PlanetCardDTO dto = new PlanetCardDTO();
        dto.setPlanets(planets);
        super.populateDTO(dto);
        return dto;
    }
}
