package it.polimi.ingsw.model.Deck;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Card.CardLevel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * Represents all the Card of the game with level less than two.
 *
 * @author Alessandro Palliccia
 */
public class DeckMaster extends Deck implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * DeckMaster constructor, it creates all cardsLevelTwo instances
     */
    private static final Logger logger = LogManager.getLogger(LobbyController.class);
    //Used for debug purposes, in this mode only one type of card is available
    private transient final boolean CUSTOM_MODE_ENABLED = false;


/*================================CONSTRUCTORS AREA==================================*/
    public DeckMaster() {
        cards = new ArrayList<>();
        createCardsLevelTwo();
    }

    /**
     * class constructor that creates the cards based on the type of the game and its level
     *
     * @param trial
     */
    public DeckMaster(boolean trial) {
        cards = new ArrayList<>();
        if (trial) createCardsTrial();
        else if (!CUSTOM_MODE_ENABLED) createCardsLevelTwo();
        else createCustomCards();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Generates small decks used in the building phase of the game
     *
     * @return a SmallDeck
     */
    public SmallDeck generateSmallDeck() {
        ArrayList<Card> tmp = new ArrayList<>();
        Card tmpCard;

        //generates one Card of level ONE according to level two game rules
        while (true) {
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if (tmpCard.getLevel().equals(CardLevel.ONE)) {
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
            }
        }

        //generates two Card of level TWO according to level two game rules
        while (true) {
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if (tmpCard.getLevel().equals(CardLevel.TWO)) {
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
            }
        }
        while (true) {
            tmpCard = cards.get(new Random().nextInt(cards.size()));
            if (tmpCard.getLevel().equals(CardLevel.TWO)) {
                cards.remove(tmpCard);
                tmp.add(tmpCard);
                break;
            }
        }
        return new SmallDeck(tmp);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gets the only one small deck used in trial games
     *
     * @return the newly generated small deck of only trial cards
     */
    public SmallDeck getTrialDeck() {
        return new SmallDeck(cards);
    }

    /**
     * Initializes and populates the 'cards' field by reading card data from JSON files
     * located in a specific directory. This method loads all level two cards in the game.
     */
    private void createCardsLevelTwo() {

        //Add the path to the index
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream indexReader = getClass().getClassLoader().getResourceAsStream("cardsLevelTwo/index.txt");
             BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader));
        ) {
            String fileName = indexBufferedReader.readLine();
            while (fileName != null) {

                try (
                        InputStream fileReader = getClass().getClassLoader().getResourceAsStream("cardsLevelTwo/" + fileName);
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader));
                ) {
                    tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
                    }));
                }

                fileName = indexBufferedReader.readLine();
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cards = new ArrayList<>(tmp);
    }

    /**
     * Initializes and populates the 'cards' field by reading card data from JSON files
     * located in a specific directory. This method loads all trial cards in the game.
     */
    private void createCardsTrial() {
        //Add the path to the index
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream fileReader = getClass().getClassLoader().getResourceAsStream("cardsTrial/trialCards.json");
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader));
        ) {
            tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
            }));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cards = new ArrayList<>(tmp);
    }

    /**
     * Initializes and populates the 'cards' field with custom game cards by reading data
     * from a JSON file. This should be used only for DEBUG PURPOSES.
     */
    private void createCustomCards() {
        String CUSTOM_CARDS_PATH = "abandonedShipCards.json";

        logger.warn("CUSTOM MODE ENABLED, THIS IS NOT A PRODUCTION CODE!");
        logger.warn("If you are not debugging, please remove the 'CUSTOM_MODE_ENABLED' flag!");
        logger.warn("YOU CAN DISABLE CUSTOM MODE AT THE TOP OF DECKMASTER CLASS");
        logger.warn("The custom cards path is: " + CUSTOM_CARDS_PATH);


        //Add the path to the index
        ArrayList<Card> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream fileReader = getClass().getClassLoader().getResourceAsStream("customgames/" + CUSTOM_CARDS_PATH);
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader));
        ) {
            tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>() {
            }));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cards = new ArrayList<>(tmp);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public DeckMaster clone() {
        return (DeckMaster) super.clone();
    }

}
