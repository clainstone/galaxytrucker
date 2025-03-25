package it.polimi.ingsw.model.deck;


import it.polimi.ingsw.model.card.*;
import java.util.ArrayList;
import java.util.Random;

/**Represents all the card of the game with level less than two.
 * @author Alessandro Palliccia
 */
public class DeckMaster extends Deck {
    private int numOfDeckGenerated;
    private int currentNumOfCards;
    private ArrayList<Card> trialDeck;
    /**
     * Class constructor
     */
    public DeckMaster(){
        numOfDeckGenerated = 0;
        numOfCards=40;
        currentNumOfCards=numOfCards;
        cards = new ArrayList<>();
        trialDeck = new ArrayList<>();
        //crea tutte le carte non di prova
        //crea tutte le carte di prova
    }

    /**
     * Generate small decks used in the building phase of the game
     * @return a SmallDeck
     */
    public SmallDeck generateSmallDeck(){
        cards.addAll(trialDeck);
        int count1=0;
        int count2=0;
        ArrayList<Card> tmp = new ArrayList<Card>();
        Card tmpCard;
        while(count1<1){
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.ONE)){
                count1++;
                currentNumOfCards--;
                tmp.add(tmpCard);
            }
        }
        while(count2<2){
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.TWO)){
                count2++;
                currentNumOfCards--;
                tmp.add(tmpCard);
            }
        }
        return new SmallDeck(tmp);
    }

    public SmallDeck generateTrialDeck(){
        return new SmallDeck(trialDeck);
    }
}
