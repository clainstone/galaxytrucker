package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SmugglersCard;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serializable;
import java.util.ArrayList;

public class SmugglersCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    private ArrayList<Goods> goodsList;

    public SmugglersCardDTO() {}

    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }

    @Override
    public Card toEntity() {
        SmugglersCard card = new SmugglersCard();
        super.toEntity(card);
        card.setGoodsList(this.goodsList);
        return card;
    }

    public SmugglersCardDTO clone()  {
        SmugglersCardDTO card = (SmugglersCardDTO) super.clone();
        card.goodsList = new ArrayList<>(this.goodsList);
        return card;
    }


}