package it.polimi.ingsw.model.Card;



import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AbandonedStationCardDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.view.tui.PrintVisitor;

import java.io.Serializable;
import java.util.*;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard extends AttributeCards implements Serializable {
    private ArrayList<Goods> goodsList;


    /**
     * Default constructor
     */
    public AbandonedStationCard() {
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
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
        AbandonedStationCardDTO dto = new AbandonedStationCardDTO();
        dto.setGoodsList(goodsList);
        super.toDTO(dto);
        return dto;
    }
}


