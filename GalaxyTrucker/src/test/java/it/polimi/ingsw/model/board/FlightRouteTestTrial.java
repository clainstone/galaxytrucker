package it.polimi.ingsw.model.board;

import it.polimi.ingsw.model.player.*;
import it.polimi.ingsw.model.board.*;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Random;

import static junit.framework.Assert.assertEquals;


public class FlightRouteTestTrial{
    private FlightRoute route;
    private Player player1;
    private Player player2;
    private Player player3;
    private Player player4;
    Random rand = new Random();

    @Before
    public void setUp(){
        route = new FlightRoute(true);
        player1=new Player("1", null, null);
        player2=new Player("2", null, null);
        player3=new Player("3", null, null);
        player4=new Player("4", null, null);
        //route.setStartingPos(player1);
        //route.setStartingPos(player2);
        //route.setStartingPos(player3);
        //route.setStartingPos(player4);
        rand = new Random();
    }

    @Test
    public void testAddFirstPlayer(){
        assertEquals(0, player1.getPlayerPos());
    }
    @Test
    public void testAddSecondPlayer(){
        assertEquals(-2, player2.getPlayerPos());
    }

    @Test
    public void doubledTest(){
        player1.setPlayerPos(17);
        route.checkDoubled();
        assertEquals(true, player2.getIfDoubled());
        assertEquals(true, player3.getIfDoubled());
        assertEquals(true, player4.getIfDoubled());
    }
    @Test
    public void addPlayerPosTest(){
        assertEquals(18, route.nextEmptyPosition(player1, 15));
        assertEquals(-1, route.nextEmptyPosition(player4, 1));
        assertEquals(-1, route.nextEmptyPosition(player3, 1));
        assertEquals(1, route.nextEmptyPosition(player2, 2));
        assertEquals(21, route.nextEmptyPosition(player1, 18));
    }
    @Test
    public void addPlayerPosTest2ForPlayersOrder(){
        route.addPlayerPos(player2,2);
        assertEquals(player2, route.getPlayersOrderList().get(0));
        assertEquals(true,checkPlayersOrder());
        for(int i=0; i<100000;i++){
            route.addPlayerPos(player1,rand.nextInt(200));
            route.addPlayerPos(player2,rand.nextInt(200));
            route.addPlayerPos(player3,rand.nextInt(200));
            route.addPlayerPos(player4,rand.nextInt(200));
            assertEquals(true, checkPlayersOrder());
            assertEquals(true, route.getPlayersOrderList().get(0).isFirstPlayer());
        }

    }

    public boolean checkPlayersOrder(){
        for(int i=0; i<route.getPlayersOrderList().size()-1; i++){
            if(route.getPlayersOrderList().get(i).getPlayerPos()<=route.getPlayersOrderList().get(i+1).getPlayerPos()) return false;
        }
        return true;
    }
}

