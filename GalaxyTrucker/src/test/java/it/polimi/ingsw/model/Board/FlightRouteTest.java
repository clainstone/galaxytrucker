package it.polimi.ingsw.model.Board;

import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.model.Player.*;
import org.junit.Test;

import java.util.Random;
import static org.junit.Assert.*;


//da correggere

public class FlightRouteTest {
        /*
        @Test
        public void setUp(){
            route = new FlightRoute(true);
            assertEquals(-2, route.getSecondStartingPos());
            assertEquals(0, route.getFirstStartingPos());
            assertEquals(-3, route.getThirdStartingPos());
            assertEquals(-4, route.getFourthStartingPos());
            assertEquals(18, route.getMaxPos());

            FlightRoute route2 = new FlightRoute(false);
            assertEquals(-3, route2.getSecondStartingPos());
            assertEquals(0, route2.getFirstStartingPos());
            assertEquals(-5, route2.getThirdStartingPos());
            assertEquals(-6, route2.getFourthStartingPos());
            assertEquals(24, route2.getMaxPos());

            assertEquals(4, route.getPlayersOrderList().size());

            /*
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
        */
        /*
        @Test
        public void TestsetStartingPos() throws AlreadyTakenPositionException {
            FlightRoute route1 = new FlightRoute(true);
            route1.setStartingPos(player1, 1);
            route1.setStartingPos(player2, 2);
            route1.setStartingPos(player3, 3);
            route1.setStartingPos(player4, 4);
            assertEquals(player1, route1.getPlayersOrderList().get(0));
            assertEquals(player2, route1.getPlayersOrderList().get(1));
            assertEquals(player3, route1.getPlayersOrderList().get(2));
            assertEquals(player4, route1.getPlayersOrderList().get(3));
            assertThrows(AlreadyTakenPositionException.class, () -> route1.setStartingPos(player1, 3));


        }

         */
        /*
        @Test
        public void TestnextEmptyPosition(){
            FlightRoute route1 = new FlightRoute(true);

        }
    /*
        @Test
        public void testAddFirstPlayer(){
            assertEquals(0, player1.getPlayerPos());
        }

     */
    /*
        @Test
        public void TestisLastPlayer() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            assertTrue(route.isLastPlayer(player4));
        }

     */
        /*
        @Test
        public void TestgetFirstPlayer() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            assertEquals(player1, route.getFirstPlayer());
        }
        @Test
        public void TestremovePlayer() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            route.removePlayer(player4);
            assertEquals(3, route.getSizeroute());
        }

         */

        /*
        @Test
        public void doubledTest() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            player1.setPlayerPos(65);
            route.checkDoubled();
            assertEquals(true, player2.getIfDoubled());
            assertEquals(true, player3.getIfDoubled());
            assertEquals(true, player4.getIfDoubled());
            player2.setIfDoubled(false);
            player3.setIfDoubled(false); //vanno risettati a false in quanto checkdoubled li settava prima tutti a true
            player4.setIfDoubled(false);
            player1.setPlayerPos(14);
            route.checkDoubled();
            assertEquals(false, player2.getIfDoubled());
            assertEquals(false, player3.getIfDoubled());
            assertEquals(false, player4.getIfDoubled());
        }

         */
        /*
        @Test
        public void nextEmptyPositionTest() throws AlreadyTakenPositionException {
            FlightRoute route1 = new FlightRoute(true);
            route1.setStartingPos(player1, 1);
            route1.setStartingPos(player2, 2);
            route1.setStartingPos(player3, 3);
            assertEquals(18, route1.nextEmptyPosition(player1, 16));
            assertEquals(36, route1.nextEmptyPosition(player1, 32));
            assertEquals(72, route1.nextEmptyPosition(player1, 64));
            assertEquals(16, route1.nextEmptyPosition(player2, 16));
            assertEquals(15, route1.nextEmptyPosition(player3, 16));
            assertEquals(15, route1.nextEmptyPosition(player3, 16));
            assertEquals(1, route1.nextEmptyPosition(player3, 2));
            assertEquals(-1, route1.nextEmptyPosition(player3, 1));
            assertEquals(2, route1.nextEmptyPosition(player3, 3));
            assertEquals(1, route1.nextEmptyPosition(player2, 2));
            assertEquals(20, route1.nextEmptyPosition(player1, 18));
            assertEquals(-1, route1.nextEmptyPosition(player1, -1));
            assertEquals(-4, route1.nextEmptyPosition(player1, -2));
            assertEquals(-4, route1.nextEmptyPosition(player2, -1));
            assertEquals(-21, route1.nextEmptyPosition(player3, -16));
            assertEquals(-20, route1.nextEmptyPosition(player2, -16));
        }

         */

        /*
        @Test
        public void TestcheckDoubledplayer() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            player1.setPlayerPos(65);
            assertTrue(route.checkDoubled(player2));
            player1.setPlayerPos(0);
            assertFalse(route.checkDoubled(player2));
        }

        @Test
        public void TestaddPlayerPos() throws AlreadyTakenPositionException {
            FlightRoute route1 = new FlightRoute(true);
            route1.setStartingPos(player1, 1);
            route1.setStartingPos(player2, 2);
            route1.setStartingPos(player3, 3);
            route1.setStartingPos(player4, 4);
            route1.addPlayerPos(player1, 18);
            assertEquals(21, player1.getPlayerPos());
            route1.addPlayerPos(player2, 40);
            assertTrue(route1.isFirstPlayer(player2));

        }



        @Test
        public void TestgetNextPlater() throws AlreadyTakenPositionException {
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.setStartingPos(player4, 4);
            assertEquals(player1, route.getNextPlayer(player2));
        }

         */

    /*
        @Test
        public void TestcheckDoubled() throws AlreadyTakenPositionException {
            route.checkDoubled();
            route.setStartingPos(player1, 1);
            route.setStartingPos(player2, 2);
            route.setStartingPos(player3, 3);
            route.nextEmptyPosition(player1, 36);

        }
    */


        /*
        public boolean checkPlayersOrder(){
            for(int i=0; i<route.getPlayersOrderList().size()-1; i++){
                if(route.getPlayersOrderList().get(i).getPlayerPos()<=route.getPlayersOrderList().get(i+1).getPlayerPos()) return false;
            }
            return true;
        }
         */
}
