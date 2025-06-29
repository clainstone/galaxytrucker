package it.polimi.ingsw.dto.dto.Card;


import it.polimi.ingsw.model.Card.AbandonedStationCard;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Data Transfer Object for AbandonedStationCard.
 */
public class AbandonedStationCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Goods> goodsList;

    /**
     * empty class constructor
     */
    public AbandonedStationCardDTO() {
    }

    /**
     * getter of the GoodsList
     * @return
     */
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    /**
     * setter of the Good
     * @param goodsList
     */
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    /**
     * getter of the card, it creates an abandonedStationCard instance and populates it.
     * @return card
     */
    @Override
    public Card getEntity() {
        AbandonedStationCard card = new AbandonedStationCard();
        super.populateEntity(card);
        card.setGoodsList(this.goodsList);
        return card;
    }

    public AbandonedStationCardDTO clone() {

        AbandonedStationCardDTO card = (AbandonedStationCardDTO) super.clone();
        card.goodsList = new ArrayList<>(this.goodsList);
        return card;

    }
}