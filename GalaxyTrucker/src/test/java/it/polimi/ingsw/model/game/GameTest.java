package it.polimi.ingsw.model.game;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.messages.ModelStateMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.card.Card;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.deck.DeckMaster;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameTest {
    private static InputMessage inputMessage;
    private static   LinkedBlockingQueue<ModelStateMessage> queue;
    @BeforeClass
    public static void setUpBeforeClass()  {
        queue = new LinkedBlockingQueue<>();
        ObjectMapper mapper = new ObjectMapper();
        try(
                FileReader reader = new FileReader("src/main/resources/messages/startmessages/startMessage.json");
                BufferedReader bufferedReader = new BufferedReader(reader)
        ){
            inputMessage = mapper.readValue(bufferedReader, InputMessage.class);
            System.out.println(inputMessage.getAttributesMap().get("FourthPlayerNick"));
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test
    public void testGame() throws InterruptedException {
        Game game = new Game(inputMessage, queue); //non crea alcune tessere
    }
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
        ;
        for(Card card : deckMaster.getCards()){
            System.out.println(card.toString() + "   "+ card.getUniqueID());
        }

    }






}
