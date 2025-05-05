package it.polimi.ingsw.model.Deck;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.model.Card.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**Represents all the Card of the game with level less than two.
 * @author Alessandro Palliccia
 */
public class DeckMaster extends Deck implements Serializable {
    private int currentNumOfCards;
    /**
     * DeckMaster constructor, it creates all cards instances
     */
    public DeckMaster(){
        numOfCards=34;
        currentNumOfCards=numOfCards;
        cards = new ArrayList<>();
        createCards();
    }


    /**
     * Generates small decks used in the building phase of the game
     * @return a SmallDeck
     */
    public SmallDeck generateSmallDeck(){
        int count1=0;
        int count2=0;
        ArrayList<Card> tmp = new ArrayList<>();
        Card tmpCard;
        while(count1<1){ //generates one Card of level ONE according to level two game rules
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.ONE)){
                count1++;
                currentNumOfCards--;
                cards.remove(tmpCard);
                tmp.add(tmpCard);
            }
        }
        while(count2<2){ //generates two Card of level TWO according to level two game rules
            tmpCard = cards.get(new Random().nextInt(currentNumOfCards));
            if(tmpCard.getLevel().equals(CardLevel.TWO)){
                count2++;
                currentNumOfCards--;
                cards.remove(tmpCard);
                tmp.add(tmpCard);
            }
        }
        return new SmallDeck(tmp);
    }

    /**
     * Generates the only one small deck used in trial games
     * @return the newly generated small deck of only trial cards
     */
    public SmallDeck generateTrialDeck(){
        ArrayList<Card> tmp = new ArrayList<>();
        for(Card card : cards){
            if(card.isTrialRunCard()) tmp.add(card);
        }
        return new SmallDeck(tmp);
    }

    /**
     * Getter of attribute CurrentNumOfCards
     * @return the value of currentNumOfCards
     */
    public int getCurrentNumOfCards(){
        return currentNumOfCards;
    }

    private void createCards(){
        String stdPath = "src/main/resources/cards";
        Set<String> fileSet = listFilesUsingJavaIO(stdPath);
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        for(String file : fileSet){
            try(
                    FileReader reader = new FileReader(stdPath + "/" + file);
                    BufferedReader bufferedReader = new BufferedReader(reader);
            ){
               tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>(){}));
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
        cards = new ArrayList<>(tmp);
    }

    public Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(new File(dir).listFiles())
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }
}
