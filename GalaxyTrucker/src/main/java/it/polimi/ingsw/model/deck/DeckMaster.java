package it.polimi.ingsw.model.deck;


import it.polimi.ingsw.model.card.*;
import java.util.ArrayList;
import java.util.Random;
//This class need to be tested right after we instantiate all components
/**Represents all the card of the game with level less than two.
 * @author Alessandro Palliccia
 */
public class DeckMaster extends Deck {
    private int currentNumOfCards;
    private ArrayList<Card> trialDeck;
    /**
     * DeckMaster constructor, it creates all cards instances
     */
    public DeckMaster(){
        numOfCards=40;
        currentNumOfCards=numOfCards;
        cards = new ArrayList<>();
        trialDeck = new ArrayList<>();
        //crea tutte le carte non di prova
        //crea tutte le carte di prova
    }

    /**
     * Generates small decks used in the building phase of the game
     * @return a SmallDeck
     */
    public SmallDeck generateSmallDeck(){
        cards.addAll(trialDeck);
        int count1=0;
        int count2=0;
        ArrayList<Card> tmp = new ArrayList<>();
        Card tmpCard;
        while(count1<1){ //generates one card of level ONE according to level two game rules
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.ONE)){
                count1++;
                currentNumOfCards--;
                tmp.add(tmpCard);
            }
        }
        while(count2<2){ //generates two card of level TWO according to level two game rules
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.TWO)){
                count2++;
                currentNumOfCards--;
                tmp.add(tmpCard);
            }
        }
        return new SmallDeck(tmp);
    }

    /**
     * Generates the only one small deck used in trial games
     * @return
     */
    public SmallDeck generateTrialDeck(){
        return new SmallDeck(trialDeck);
    }
}
