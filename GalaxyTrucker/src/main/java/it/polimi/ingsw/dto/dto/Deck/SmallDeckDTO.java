package it.polimi.ingsw.dto.dto.Deck;

import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Card.CardLevel;
import it.polimi.ingsw.model.Deck.SmallDeck;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static it.polimi.ingsw.lobby.Lobby.logger;


public class SmallDeckDTO implements Cloneable, Serializable {

    ArrayList<CardDTO> cards;

    public SmallDeckDTO() {
    }

    public ArrayList<CardDTO> getCards() {
        return cards;
    }

    public void setCards(ArrayList<CardDTO> cards) {
        this.cards = cards;
    }

    public SmallDeck toEntity() {
        SmallDeck smallDeck = new SmallDeck();
        if (cards != null) smallDeck.setCards(this.cards.stream().map(CardDTO::toEntity).collect(Collectors.toCollection(ArrayList::new)));
        return smallDeck;
    }

    public SmallDeckDTO clone() {
        try {
            SmallDeckDTO smallDeckDTO = (SmallDeckDTO) super.clone();
            smallDeckDTO.cards = this.cards;
            return smallDeckDTO;
        } catch (CloneNotSupportedException e) {
            logger.error(e.getMessage());
            throw new RuntimeException();
        }
    }


}
