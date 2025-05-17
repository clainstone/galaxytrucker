package it.polimi.ingsw.model.Deck;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.model.Card.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**Represents all the Card of the game with level less than two.
 * @author Alessandro Palliccia
 */
public class DeckMaster extends Deck implements Serializable {
    /**
     * DeckMaster constructor, it creates all cards instances
     */
    private static final Logger logger = LogManager.getLogger(LobbyController.class);


    public DeckMaster(){
        cards = new ArrayList<>();
        createCards();
    }


    /**
     * Generates small decks used in the building phase of the game
     * @return a SmallDeck
     */
    public SmallDeck generateSmallDeck(){
        ArrayList<Card> tmp = new ArrayList<>();
        Card tmpCard;

        //generates one Card of level ONE according to level two game rules
        while(true){
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if(tmpCard.getLevel().equals(CardLevel.ONE)){
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
            }
        }

        //generates two Card of level TWO according to level two game rules
        while(true){
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if(tmpCard.getLevel().equals(CardLevel.TWO)){
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
            }
        }
        while(true){
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if(tmpCard.getLevel().equals(CardLevel.TWO)){
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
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
        cards.removeAll(tmp);
        return new SmallDeck(tmp);
    }

    /**
     * Initializes and populates the `cards` field by reading card data from JSON files
     * located in a specific directory. The method processes each file in the directory,
     * deserializes its content into `Card` objects, and aggregates the cards into the `cards` list.
     */
    private void createCards(){
        String stdPath = "src/main/resources/cards";
        Set<String> fileSet = listFilesUsingJavaIO(stdPath);
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        for(String file : fileSet){
            try(
                    FileReader reader = new FileReader(stdPath + "/" + file);
                    BufferedReader bufferedReader = new BufferedReader(reader);
            ){
               tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>(){}));
            }
            catch (Exception e){
                logger.error(e);
            }
        }
        cards = new ArrayList<>(tmp);
    }


    /**
     * Lists all file names (excluding directories) in the specified directory.
     * @param dir The path of the directory to scan for files.
     * @return A set of strings containing the names of all files in the specified directory.
     */
    private Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(Objects.requireNonNull(new File(dir).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }
}
