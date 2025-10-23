package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.controller.visitor.CardVisitor;
import it.polimi.ingsw.dto.dto.Card.AbandonedStationCardDTO;
import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Goods.Goods;

import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class AbandonedStationCard extends AttributeCards {
    private ArrayList<Goods> goodsList;


/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Default constructor,
     */
    public AbandonedStationCard() {
    }


/*================================GETTERS AREA==================================*/
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }


//*================================SETTERS AREA==================================*/
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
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
        AbandonedStationCardDTO dto = new AbandonedStationCardDTO();
        dto.setGoodsList(goodsList);
        super.populateDTO(dto);
        return dto;
    }
}


