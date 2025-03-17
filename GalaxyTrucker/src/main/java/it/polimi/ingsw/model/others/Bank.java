package it.polimi.ingsw.model.others;

import java.util.LinkedList;
import java.util.NoSuchElementException;

public class Bank {
    private final Game game;
    private LinkedList<Goods> redGoodsAvailable, yellowGoodsAvailable, greenGoodsAvailable, blueGoodsAvailable;

    public Bank(Game currentGame) {
        this.game = currentGame;
        redGoodsAvailable = new LinkedList<>();
        goodsAssigner(12, GoodsColor.RED, redGoodsAvailable);

        yellowGoodsAvailable = new LinkedList<>();
        goodsAssigner(17, GoodsColor.YELLOW, yellowGoodsAvailable);

        greenGoodsAvailable = new LinkedList<>();
        goodsAssigner(13, GoodsColor.GREEN, greenGoodsAvailable);

        blueGoodsAvailable = new LinkedList<>();
        goodsAssigner(14, GoodsColor.BLUE, blueGoodsAvailable);
    }

    private void goodsAssigner(int numberOfGoods, GoodsColor colorOfGoods, LinkedList<Goods> outputList) { //questo è un metodo ausiliario al costruttore, e serve per istanziare e assegnare i Goods ai giusti LinkedList<Goods>
        for(int i = 0; i < numberOfGoods; i++) {
            Goods currentGood = new Goods(colorOfGoods);
            outputList.addFirst(currentGood);
        }
    }

    public CrewMember getHumanCrewMember() {
        return new CrewMember(FALSE);
    }

    public Alien getAlien(AlienColor color) {
        return new Alien(TRUE, color);
    }

    public Goods getGoods(GoodsColor type) {
        switch(type) {
            case RED:
                try {
                    return redGoodsAvailable.removeFirst();
                }
                catch(NoSuchElementException e) { //vuol dire che non ci sono più altre merci di questo colore disponibili
                    return null;
                }
            case YELLOW:
                try {
                    return yellowGoodsAvailable.removeFirst();
                }
                catch(NoSuchElementException e) { //vuol dire che non ci sono più altre merci di questo colore disponibili
                    return null;
                }
            case GREEN:
                try {
                    return greenGoodsAvailable.removeFirst();
                }
                catch(NoSuchElementException e) { //vuol dire che non ci sono più altre merci di questo colore disponibili
                    return null;
                }
            case BLUE:
                try {
                    return blueGoodsAvailable.removeFirst();
                }
                catch(NoSuchElementException e) { //vuol dire che non ci sono più altre merci di questo colore disponibili
                    return null;
                }
        }
    }

    public void removeGoods(Goods specificGoods) {
        GoodsColor type = specificGoods.getColor();
        switch(type) {
            case RED:
                redGoodsAvailable.addFirst(specificGoods);
                break;
            case YELLOW:
                yellowGoodsAvailable.addFirst(specificGoods);
                break;
            case GREEN:
                greenGoodsAvailable.addFirst(specificGoods);
                break;
            case BLUE:
                blueGoodsAvailable.addFirst(specificGoods);
                break;
        }
    }
}
