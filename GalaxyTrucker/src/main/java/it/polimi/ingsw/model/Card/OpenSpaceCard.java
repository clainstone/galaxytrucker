package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.OpenSpaceCardDTO;
import it.polimi.ingsw.client.tui.PrintVisitor;

/**
 * @author Alessandro Palliccia
 */
public class OpenSpaceCard extends Card  {
    /**
     * Empty class constructor
     */
    public OpenSpaceCard() {}
    /**
     * accept method for the visitor pattern for the cardVisitor.
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }
    /**
     * accept method for the visitor pattern for the attributeExtractorVisitor.
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor){
        attributeExtractorVisitor.visit(this);
    }
    /**
     * accept method for the visitor pattern for the PrintVisitor.
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor){
        printVisitor.visit(this);
    }

    /**
     * getter of DTO
     * @return dto
     */
    public CardDTO getDTO(){
        OpenSpaceCardDTO dto = new OpenSpaceCardDTO();
        super.populateDTO(dto);
        return dto;
    }
}
