package it.polimi.ingsw.model.Card;


import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SmugglersCardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards implements Serializable {
    private ArrayList<Goods> goodsList;

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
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
        SmugglersCardDTO dto = new SmugglersCardDTO();
        dto.setGoodsList(goodsList);
        super.toDTO(dto);
        return dto;
    }
}
