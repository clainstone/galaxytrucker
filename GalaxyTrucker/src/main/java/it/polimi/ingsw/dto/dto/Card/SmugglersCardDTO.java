package it.polimi.ingsw.dto.dto.Card;

import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.SmugglersCard;
import it.polimi.ingsw.model.Goods.Goods;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class SmugglersCardDTO extends AttributeCardsDTO implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private ArrayList<Goods> goodsList;

/*================================CONSTRUCTORS AREA==================================*/
    public SmugglersCardDTO() {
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
     * Creates a SmugglersCard instance from this DTO.
     *
     * @return a new SmugglersCard
     */
    @Override
    public Card getEntity() {
        SmugglersCard card = new SmugglersCard();
        super.populateEntity(card);
        card.setGoodsList(this.goodsList);
        return card;
    }

    public SmugglersCardDTO clone() {
        SmugglersCardDTO card = (SmugglersCardDTO) super.clone();
        card.goodsList = new ArrayList<>(this.goodsList);
        return card;
    }


}