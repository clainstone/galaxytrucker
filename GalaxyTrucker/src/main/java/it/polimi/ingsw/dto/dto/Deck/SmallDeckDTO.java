package it.polimi.ingsw.dto.dto.Deck;

import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Deck.SmallDeck;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class SmallDeckDTO {

    ArrayList<CardDTO> cards;

    public SmallDeckDTO() {
    }

    public ArrayList<CardDTO> getCards() {
        return cards;
    }

    public void setCards(ArrayList<CardDTO> cards) {
        this.cards = cards;
    }

    public SmallDeck toEntity(){
        SmallDeck smallDeck = new SmallDeck();
        smallDeck.setCards(this.cards.stream().map(CardDTO::toEntity).collect(Collectors.toCollection(ArrayList::new)));
        return smallDeck;
    }


}
