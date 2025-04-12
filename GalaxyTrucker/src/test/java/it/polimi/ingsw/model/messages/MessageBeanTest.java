package it.polimi.ingsw.model.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.messages.MessageBean;
import it.polimi.ingsw.model.deck.DeckMaster;
import org.junit.jupiter.api.Test;

public class MessageBeanTest {



    @Test
    public void SerializationTest(){

        MessageBean messageBean = new MessageBean("PLAYER1", null);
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


    }
}
