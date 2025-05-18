package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.PlanetCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class PlanetCard extends AttributeCards implements Serializable {
    private ArrayList<Planet> planets;

    public PlanetCard() {}

    public void setPlanets(ArrayList<Planet> planets) {
        this.planets = planets;
    }
    public ArrayList<Planet> getPlanets() {
        return planets;
    }

    public int getNumOfPlanets() {
        return planets.size();
    }

    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }

    @Override
    public void accept(PrintVisitor printVisitor){
        printVisitor.visit(this);
    }

    public CardDTO toDTO(){
        PlanetCardDTO dto = new PlanetCardDTO();
        dto.setPlanets(planets);
        super.toDTO(dto);
        return dto;
    }
}
