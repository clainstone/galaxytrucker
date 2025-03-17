package it.polimi.ingsw.model.others;

/**
 * Goods class. An instance of this class represents a stack of Goods of a specific color.
 * @author Daniele Panza
 */
public class Goods {
    private final GoodsColor color;

    /**
     * Class constructor.
     * @param color defines what is the color of the stack of Goods
     */
    protected Goods(GoodsColor color) {
        this.color = color;
    }

    /**
     * Gives info on what is the color of the stack of Goods.
     * @return the color of the stack of Goods, as a GoodsColor enum
     */
    public GoodsColor getColor() {
        return color;
    }
}
