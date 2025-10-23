package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AbandonedShipCardDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedShipCard extends AttributeCards {

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Default constructor
     */
    public AbandonedShipCard() {
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * application of the visitor design patter for the card visitor.
     *
     * @param cardVisitor
     */
    @Override
    public void accept(CardVisitor cardVisitor) {
        cardVisitor.visit(this);
    }

    /**
     * application of the visitor design patter for the attributeExtractorVisitor.
     *
     * @param attributeExtractorVisitor
     */
    @Override
    public void accept(AttributeExtractorVisitor attributeExtractorVisitor) {
        attributeExtractorVisitor.visit(this);
    }

    /**
     * application of the visitor design patter for the printVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }

    public CardDTO getDTO() {
        AbandonedShipCardDTO dto = new AbandonedShipCardDTO();
        super.populateDTO(dto);
        return dto;
    }
}
