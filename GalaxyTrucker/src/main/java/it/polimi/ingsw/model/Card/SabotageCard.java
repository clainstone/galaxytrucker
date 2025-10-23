package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SabotageCardDTO;

/**
 * @author Alessandro Palliccia
 */
public class SabotageCard extends Card {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Empty class constructor
     */
    public SabotageCard() {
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
     * getter of DTO
     *
     * @return dto
     */
    public CardDTO getDTO() {
        SabotageCardDTO dto = new SabotageCardDTO();
        super.populateDTO(dto);
        return dto;
    }
}
