package it.polimi.ingsw.model.game;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.messages.ModelStateMessage;
import it.polimi.ingsw.model.Game.Game;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameTest {
    private static InputMessage inputMessage;
    private static   LinkedBlockingQueue<ModelStateMessage> queue;
    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        queue = new LinkedBlockingQueue<>();
        ObjectMapper mapper = new ObjectMapper();
        try(
                FileReader reader = new FileReader("src/main/resources/messages/startmessages/startMessage.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ){
            inputMessage = mapper.readValue(bufferedReader, InputMessage.class);
            System.out.println(inputMessage.getAttributesMap().get("FourthPlayerNick"));
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test
    public void testGame() {
        Game game = new Game(inputMessage, queue);
    }




}
