package it.polimi.ingsw.model.Deck;

import it.polimi.ingsw.model.Card.Card;
import org.junit.Test;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DeckMasterTest {

    @Test
    public void createCardsTest(){
        String stdPath = "src/main/resources/cardsLevelTwo";
        Set<String> fileSet = listFilesUsingJavaIO(stdPath);
        for (String file : fileSet) {
            System.out.println(file);
        }
    }

    public Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(new File(dir).listFiles())
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }
    @Test
    public void ClassConstructorTest(){
        DeckMasterTest deck = new DeckMasterTest();
    }

    @Test
    public void TestGenerateSmallDeck(){
        DeckMaster deck = new DeckMaster();
        SmallDeck smalldeck = deck.generateSmallDeck();
        for(Card card: smalldeck.getCards()){
            System.out.println(card.getName());
        }
    }
    @Test
    public void TestgenerateTrialDeck(){
        DeckMaster deck = new DeckMaster();
        SmallDeck smalldeck = deck.getTrialDeck();
        for(Card card: smalldeck.getCards()){
            System.out.println(card.getName());
        }
    }
}
