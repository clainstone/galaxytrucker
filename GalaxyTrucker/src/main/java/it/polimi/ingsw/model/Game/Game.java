package it.polimi.ingsw.model.Game;

import it.polimi.ingsw.model.board.FlightBoard;
import it.polimi.ingsw.model.player.Player;

import java.util.ArrayList;

public class Game {
        private GameState gameState;
        private int numOfCurrentPlayers;
        private Player playerinTurn;
        private FlightBoard flighBoard;
        private ArrayList<Player> playerList;

        public Game(){
            this.gameState = GameState.LOBBY;

        }

        public void setNumOfCurrentPlayers(int numOfCurrentPlayers) {
            this.numOfCurrentPlayers = numOfCurrentPlayers;
        }


        public Player getPlayerinTurn() {
                    return playerinTurn;
        }

        public FlightBoard getFlighBoard() {
            return flighBoard;
        }

        public ArrayList<Player> getPlayerList() {
            return playerList;
        }

        public void setPlayerList(ArrayList<Player> playerList) {
            if(!playerList.isEmpty()){
                this.playerList = new ArrayList<>(playerList);
            }
        }

        public int getNumOfCurrentPlayers() {
                return numOfCurrentPlayers;
        }

        public void removePlayer(Player player){
                for(Player player1: playerList) {
                    if (player1.equals(player)) {
                        playerList.remove(player);
                    }
                }
        }

        public void setPlayerinTurn(Player playerinTurn) {
            this.playerinTurn = playerinTurn;
        }

        public void setCurrentFlighBoard(FlightBoard flighBoard) {
            this.flighBoard = flighBoard;
        }

        public void addPlater(Player player){
                playerList.add(player);
        }

        public void setGameState(GameState state){
            this.gameState = state;
        }

        public GameState getGameState() {
            return gameState;}
}
