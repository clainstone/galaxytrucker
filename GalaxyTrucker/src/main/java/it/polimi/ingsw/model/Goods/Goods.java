package it.polimi.ingsw.model.Goods;

import java.io.Serial;
import java.io.Serializable;

/**
 * JAVADOC CHECKED(temp note)
 * Goods class. An instance of this class represents a stack of Goods of a specific color.
 *
 * @author Daniele Panza
 */
public class Goods implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private GoodsColor color;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor.
     *
     * @param color defines what is the color of the stack of Goods
     */
    public Goods(GoodsColor color) {
        this.color = color;
    }

    /**
     * Class constructor.
     */
    public Goods() {
    }

/*================================GETTERS AREA==================================*/
    /**
     * Gives info on what is the color of the stack of Goods.
     *
     * @return the color of the stack of Goods, as a GoodsColor enum
     */
    public GoodsColor getColor() {
        return color;
    }

//*================================SETTERS AREA==================================*/
    public void setColor(GoodsColor color) {
        this.color = color;
    }


/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Goods goods = (Goods) o;
        return color == goods.color;
    }
}
