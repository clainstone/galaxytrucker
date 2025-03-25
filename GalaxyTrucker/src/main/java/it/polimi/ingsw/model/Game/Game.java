package it.polimi.ingsw.model.Game;

import java.util.ArrayList;

public class Game {
        private GameState gameState;
        private int numOfCurrentPlayers;
        private Player playerinTurn;
        private FlighBoard flighBoard;
        private ArrayList<Player> playerList;

        public Game(){
            this.gameState = GameState.LOBBY;

        }


    public Player getPlayerinTurn() {
        return playerinTurn;

    }

    public FlighBoard getCurrentFlighBoard() {
        return flighBoard;
    }

    public ArrayList<Player> getPlayerList() {
        return playerList;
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

    public void setCurrentFlighBoard(FlighBoard flighBoard) {
        this.flighBoard = flighBoard;
    }

    public void addPlater(Player player){
            playerList.add(player);
    }
}
