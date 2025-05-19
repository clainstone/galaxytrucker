package it.polimi.ingsw.dto.dto.Card;


import it.polimi.ingsw.model.Card.AbandonedStationCard;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for AbandonedStationCard.
 */
public class AbandonedStationCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    private ArrayList<Goods> goodsList;

    public AbandonedStationCardDTO() {
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    @Override
    public Card toEntity() {
        AbandonedStationCard card = new AbandonedStationCard();
        super.toEntity(card);
        card.setGoodsList(this.goodsList);
        return card;
    }

    public AbandonedStationCardDTO clone() {

        AbandonedStationCardDTO card = (AbandonedStationCardDTO) super.clone();
        card.goodsList = new ArrayList<>(this.goodsList);
        return card;

    }
}