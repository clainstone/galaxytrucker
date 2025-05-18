package it.polimi.ingsw.model.Card;


import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SlaversCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;

/**Represents the slavers Card
 * @author Alessandro Palliccia
 */
public class SlaversCard extends AttributeCards implements Serializable {
    /**
     * Default constructor
     */
    public SlaversCard() {}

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
        SlaversCardDTO dto = new SlaversCardDTO();
        super.toDTO(dto);
        return dto;
    }
}
