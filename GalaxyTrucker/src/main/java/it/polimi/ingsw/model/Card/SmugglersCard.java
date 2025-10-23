package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.dto.dto.Card.SmugglersCardDTO;
import it.polimi.ingsw.model.Goods.Goods;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class SmugglersCard extends AttributeCards {
    private ArrayList<Goods> goodsList;

/*================================GETTERS AREA==================================*/
    /**
     * setter of GoodsList
     *
     * @return goodsList
     */
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

//*================================SETTERS AREA==================================*/
    /**
     * class constructor
     *
     * @param goodsList the goods list available
     */
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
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
        SmugglersCardDTO dto = new SmugglersCardDTO();
        dto.setGoodsList(goodsList);
        super.populateDTO(dto);
        return dto;
    }
}
