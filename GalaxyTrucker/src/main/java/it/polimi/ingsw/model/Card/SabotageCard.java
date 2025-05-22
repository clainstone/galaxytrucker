package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SabotageCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class SabotageCard extends Card  {

    public SabotageCard() {}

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

    public CardDTO getDTO(){
        SabotageCardDTO dto = new SabotageCardDTO();
        super.populateDTO(dto);
        return dto;
    }
}
