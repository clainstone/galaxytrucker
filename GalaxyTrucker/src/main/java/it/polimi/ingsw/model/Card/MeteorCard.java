package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.MeteorCardDTO;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */

public class MeteorCard extends Card {
    private ArrayList<Meteor> meteorsList;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * empty class constructor
     */
    public MeteorCard() {
    }

/*================================GETTERS AREA==================================*/
    public ArrayList<Meteor> getMeteorsList() {
        return meteorsList;
    }

    public int getNumOfMeteors() {
        return meteorsList.size();
    }

//*================================SETTERS AREA==================================*/
    public void setMeteorsList(ArrayList<Meteor> meteorsList) {
        this.meteorsList = meteorsList;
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
     * getter of the MeteorCard DTO
     *
     * @return
     */
    public CardDTO getDTO() {
        MeteorCardDTO dto = new MeteorCardDTO();
        dto.setMeteorsList(meteorsList);
        super.populateDTO(dto);
        return dto;
    }
}
