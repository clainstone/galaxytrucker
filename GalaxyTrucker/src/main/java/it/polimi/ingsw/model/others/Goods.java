package it.polimi.ingsw.model.others;

/**
 * Goods class. An instance of this class represents a stack of Goods of a specific color.
 * @author Daniele Panza
 */
public class Goods {
    private GoodsColor color;

    /**
     * Class constructor.
     * @param color defines what is the color of the stack of Goods
     */
    public Goods(GoodsColor color) {
        this.color = color;
    }

    public Goods(){}

    /**
     * Gives info on what is the color of the stack of Goods.
     * @return the color of the stack of Goods, as a GoodsColor enum
     */
    public GoodsColor getColor() {
        return color;
    }

    public void setGoodsColor(String color) {
        this.color = GoodsColor.valueOf(color);
    }
}
