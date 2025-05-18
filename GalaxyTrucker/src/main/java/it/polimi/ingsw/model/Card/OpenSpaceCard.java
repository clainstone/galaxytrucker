package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.OpenSpaceCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;

/**
 * @author Alessandro Palliccia
 */
public class OpenSpaceCard extends Card implements Serializable {

    public OpenSpaceCard() {}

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
        OpenSpaceCardDTO dto = new OpenSpaceCardDTO();
        super.toDTO(dto);
        return dto;
    }
}
