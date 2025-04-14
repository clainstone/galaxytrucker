package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

import it.polimi.ingsw.model.others.Goods;
import java.util.ArrayList;
import java.util.List;


public class CargoBay extends ShipComponent {
    /**
     * This attribute is used to specify if this is the red cargo bay or the normal one
      */
    private CargoHoldType type;
    private ArrayList<Goods> goods;
    private int capacity;

    /**
     * Constructor of CargoBay
     * @param north indicates what Side is on the north side of the ShipComponent
     * @param south indicates what Side is on the south side of the ShipComponent
     * @param east indicates what Side is on the east side of the ShipComponent
     * @param west indicates what Side is on the west side of the ShipComponent
     */
    public CargoBay(Side north, Side south, Side east, Side west, CargoHoldType type, int capacity) {
        super(north, south, east, west);
        this.type = type;
        this.capacity = capacity;
        this.goods = new ArrayList<>();
        this.setLoadType(LoadType.GOODS);
    }

    /**
     * Default constructor
     */
    public CargoBay(){}

    public int getCapacity() {
        return this.capacity;
    }

    public boolean hasFreeSpace() {
        return this.goods.size() < this.capacity;
    }

    public ArrayList<Goods> getGoods() {
        return new ArrayList<>(this.goods);
    }

    public void setGoods(ArrayList<Goods> goods) {
        this.goods = new ArrayList<>(goods);
    }

    public void setType(String type) {
        this.type = CargoHoldType.valueOf(type);
    }

    public void setCapacity(String capacity) {
        this.capacity = Integer.parseInt(capacity);
    }

    /**
     * Retrieves the cargo hold type of the CargoBay.
     * @return the CargoHoldType representing the type of the cargo hold
     */
    public CargoHoldType getCargoHoldType() {
        return type;
    }
}
