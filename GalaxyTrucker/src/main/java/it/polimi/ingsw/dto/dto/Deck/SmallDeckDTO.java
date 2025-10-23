package it.polimi.ingsw.dto.dto.Deck;

import it.polimi.ingsw.dto.dto.Card.CardDTO;
import it.polimi.ingsw.model.Deck.SmallDeck;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static it.polimi.ingsw.lobby.Lobby.logger;


public class SmallDeckDTO implements Cloneable, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    ArrayList<CardDTO> cards;

/*================================CONSTRUCTORS AREA==================================*/
    public SmallDeckDTO() {
    }

/*================================GETTERS AREA==================================*/
    public ArrayList<CardDTO> getCards() {
        return cards;
    }

    /**
     * creates a new instance of the small deck, if the cards are not null the small decks is set with all the cards created.
     * if theere are no cards the small deck is still returned but would be empty.
     *
     * @return the small deck created with the cards inside
     */
    public SmallDeck getEntity() {
        SmallDeck smallDeck = new SmallDeck();
        if (cards != null)
            smallDeck.setCards(this.cards.stream().map(CardDTO::getEntity).collect(Collectors.toCollection(ArrayList::new)));
        return smallDeck;
    }

//*================================SETTERS AREA==================================*/
    public void setCards(ArrayList<CardDTO> cards) {
        this.cards = cards;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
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
