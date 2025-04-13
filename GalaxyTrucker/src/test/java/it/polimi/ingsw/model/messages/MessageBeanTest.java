package it.polimi.ingsw.model.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.deck.DeckMaster;
import it.polimi.ingsw.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MessageBeanTest {

    /*
    This test is used to check if;
        - deserialization of a MessageBean is working without any exception being thrown
        - deserialization of a MessageWrapper is working without any exception being thrown
        - serialized string of a MessageBean are equals to deserialized string nested inside a MessageWrapper
        - is it possible to serialize a MessageBean ignoring null value (it is)
     */
    @Test
    public void SerializationAndDeserializationTest(){

        MessageBean messageBean = new MessageBean(new Player("PLAYER1", null, null), null);
        messageBean.setNumOfGoods(5);
        try {
            messageBean.serializeAndPrint();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        messageBean.setPlayerIsOnline(true);
        try {
            messageBean.serializeAndPrint();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        DeckMaster deck = new DeckMaster();
        messageBean.setGameDeck(deck.generateSmallDeck());
        try {
            messageBean.serializeAndPrint();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        try {
            messageBean.serialize();
            String jsonString = messageBean.getSerializedString();
            MessageWrapper messageWrapper = new MessageWrapper(jsonString, "PLAYER1"); //only an example
            String serializedMessageWrapper = messageWrapper.serialize();
            System.out.println(serializedMessageWrapper);
            ObjectMapper objectMapper = new ObjectMapper();
            MessageWrapper NewmessageWrapper =objectMapper.readValue(serializedMessageWrapper, MessageWrapper.class);
            System.out.println(NewmessageWrapper);
            assertEquals(messageWrapper.getJsonMessage(),
                    NewmessageWrapper.getJsonMessage());
            assertEquals(messageBean.getSerializedString(), NewmessageWrapper.getJsonMessage());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }



    }
    @Test
    public void SerializationTimeTest(){
        MessageBean messageBean = new MessageBean(new Player("PLAYER1", null), null);
        DeckMaster deck = new DeckMaster();
        //messageBean.setGameDeck(deck.generateSmallDeck());
        messageBean.setCredits(5);
        messageBean.setNumOfGoods(5);
        messageBean.setPlayerIsOnline(true);
        //messageBean.setGameDeck(deck.generateSmallDeck());

        try {
            System.out.println("inizio");
            long startTime = System.nanoTime();
            messageBean.serialize();
            long endTime = System.nanoTime();
            System.out.println("Tempo di serializzazione da fuori dalla funzione");
            System.out.println(endTime - startTime);
            messageBean.setCredits(6);
            long newStartTime = System.nanoTime();
            messageBean.serialize();
            long newEndTime = System.nanoTime();
            System.out.println("Tempo di serializzazione da fuori dalla funzione");
            System.out.println(newEndTime - newStartTime);
            //Test tempo serializzazione componentPool
            ComponentPool componentPool = new ComponentPool(new ArrayList<>(), new ArrayList<>());
            long startTime2 = System.nanoTime();
            messageBean.serialize();
            long endTime2 = System.nanoTime();
            System.out.println("Tempo di serializzazione component pool");
            System.out.println(endTime2 - startTime2);
            System.out.println(componentPool.getCoveredTiles());
        }
        catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
