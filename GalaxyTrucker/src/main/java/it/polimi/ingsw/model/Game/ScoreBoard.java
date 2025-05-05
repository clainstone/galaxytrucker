package it.polimi.ingsw.model.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Player.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

@JsonIgnoreProperties(value = {"game"})

public class ScoreBoard {
    private transient Game game;

    public ScoreBoard(Game currentGame){
        this.game = currentGame;
    }

    public void showScore(){

    }

    public int calculateScore(Player currentPlayer, Ship ship){
        //qui sarebbe da fare sellgoods +
        int pos = currentPlayer.getPlayerPos();
        switch (pos){
            case 1 -> currentPlayer.addCredits(4);
            case 2 -> currentPlayer.addCredits(3);
            case 3 -> currentPlayer.addCredits(2);
            case 4 -> currentPlayer.addCredits(1);
        }

        return currentPlayer.getCredits();
        //+1 if getNumOfExposedConnectors is the lowest
        //- paylosses
    }

    public void sellGoods(Player player){
        int tot = 0;
        ArrayList<CargoBay>list = player.getShip().getShipgrid().getCargoBays();
        Iterator<CargoBay> iter = list.iterator();
        while(iter.hasNext()){
            ArrayList<Goods> list1 = iter.next().getGoods();
            Iterator<Goods> iterator = list1.iterator();
            while (iterator.hasNext()){
                GoodsColor color = iterator.next().getColor();
                switch (color){
                    case GoodsColor.BLUE -> player.addCredits(1);
                    case GoodsColor.GREEN -> player.addCredits(2);
                    case GoodsColor.YELLOW -> player.addCredits(3);
                    case GoodsColor.RED -> player.addCredits(4);
                }

            }
        }
    }

    public int paylosses(Player player){
        int loss = 0; //da finire
        return loss;
    }

    public Game getGame() {
        return game;
    }
}
