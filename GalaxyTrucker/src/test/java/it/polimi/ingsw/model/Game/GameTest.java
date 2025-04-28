package it.polimi.ingsw.model.Game;


import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Card.Card;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Deck.DeckMaster;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    public void TestSetPlayerList(){
        Game game = new Game(inputMessage, queue);
        ArrayList<Player> people = new ArrayList<>(Arrays.asList(
                new Player("Pietro", game),
                new Player("Alessandro", game),
                new Player("Giosia", game)

        ));
        game.setPlayerList(people);
        assertEquals(game.getPlayerList(), people);
    }

    @Test
    public void TestremovePlayer(){
        Game game = new Game(inputMessage, queue);
        ArrayList<Player> people = new ArrayList<>(Arrays.asList(
                new Player("Pietro", game),
                new Player("Alessandro", game),
                new Player("Giosia", game)

        ));
        game.setPlayerList(people);
        assertEquals(game.getPlayerList(), people);

        game.removePlayer(game.getPlayerList().get(0));
        assertEquals(2, game.getPlayerList().size());
    }

    @Test
    public void TestgetPlayerPositions(){
        Game game = new Game(inputMessage, queue);
        Player player = new Player("Pietro", game);
        player.setPlayerPos(40);
        Player player2 = new Player("Giosia", game);
        player2.setPlayerPos(40);
        ArrayList<Player> people = new ArrayList<>(Arrays.asList(player, player2));
        game.setPlayerList(people);
        Map<String, Integer> playerPositions = game.getPlayerPositions();
    }

    @Test
    public void TestgetShipByPlayer(){
        Game game = new Game(inputMessage, queue);
        Player player = new Player("Pietro", game);
        game.addPlayer(player);
        Ship ship = game.getShipByPlayer(player);
        game.removePlayer(player);
        assertThrows(IllegalArgumentException.class, () -> game.getShipByPlayer(player));
    }

    @Test
    public void TestgetPlayerByNickname(){
        Game game = new Game(inputMessage, queue);
        Player player = new Player("Pietro", game);
        game.addPlayer(player);
        Player player2 = game.getPlayerByNickname("Pietro");
        assertThrows(IllegalArgumentException.class, () -> game.getPlayerByNickname("Giosia"));
    }

}
