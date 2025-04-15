package it.polimi.ingsw.model.card;

import it.polimi.ingsw.model.others.*;
import java.util.ArrayList;

/**
 * @author Alessandro Palliccia
 */
public class Planet {
    private PlanetColor planetColor;
    private ArrayList<Goods> goodsList;

    public Planet() {}
    public Planet(PlanetColor planetColor, ArrayList<Goods> goodsList) {
        this.planetColor = planetColor;
        this.goodsList = goodsList;
    }

    public PlanetColor getPlanetColor() {
        return planetColor;
    }
    public void setPlanetColor(PlanetColor color) {
        this.planetColor = color;
    }

    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }

    public int getNumOfGoods() {
        return goodsList.size();
    }

}
