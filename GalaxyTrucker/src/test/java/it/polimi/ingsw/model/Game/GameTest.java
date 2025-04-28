package it.polimi.ingsw.model.Game;


import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Deck.DeckMaster;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;

//da correggere

public class GameTest {
    private static InputMessage inputMessage;
    private static LinkedBlockingQueue<Message> queue;
    @BeforeClass
    public static void setUpBeforeClass()  {
        queue = new LinkedBlockingQueue<>();
        ObjectMapper mapper = new ObjectMapper();

        try(
                FileReader reader = new FileReader("src/main/resources/messages/startmessages/initializeMessage.json");
                BufferedReader bufferedReader = new BufferedReader(reader)
        ){
            inputMessage = mapper.readValue(bufferedReader, InputMessage.class);
            //System.out.println(inputMessage.getAttributesMap().get("FourthPlayerNick"));
        }
        catch (Exception e){
            e.printStackTrace();
        }
        Game game = new Game(inputMessage, queue);
    }
    /*
    @Test
    public void testGame() throws InterruptedException {

        Game game = new Game(inputMessage, queue);
        Thread.sleep(500);
    }

     */
    @Test
    public void testComponentsCreation(){
        ArrayList<ShipComponent> componentPools = new ArrayList<>();
        ArrayList<ShipComponent> componentPools1 = new ArrayList<>();
        ComponentPool componentPool = new ComponentPool(componentPools, componentPools1);
        for(ShipComponent component : componentPool.getCoveredTiles()){
            System.out.println(component.toString() + "   "+ component.getId());
        }
    }
    @Test
    public void testCardCreation(){
        DeckMaster deckMaster = new DeckMaster();

        for(Card card : deckMaster.getCards()){
            System.out.println(card.toString() + "   "+ card.getUniqueID());
        }

    }






}
