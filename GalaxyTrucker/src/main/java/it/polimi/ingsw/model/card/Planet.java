package it.polimi.ingsw.model.card;

import java.util.ArrayList;
import it.polimi.ingsw.model.others.*;
/**
 * @author Alessandro Palliccia
 */
public class Planet {
    private PlanetColor planetColor;
    private ArrayList<Goods> goodsList;
    private int numOfGoods;
    /*public Planet(PlanetColor planetColor, ArrayList<Goods> goodsList) {
        this.planetColor = planetColor;
        this.goodsList = goodsList;
        numOfGoods = goodsList.size();
    }*/

    public PlanetColor getPlanetColor() {
        return planetColor;
    }
    public void setPlanetColor(String planetColor) {
        this.planetColor = PlanetColor.valueOf(planetColor);
    }
    public ArrayList<Goods> getGoodsList() {
        return goodsList;
    }
    public void setGoodsList(ArrayList<Goods> goodsList) {
        this.goodsList = goodsList;
    }
    public int getNumOfGoods() {
        return numOfGoods;
    }

}
