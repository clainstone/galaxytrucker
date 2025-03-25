package it.polimi.ingsw.model.components;

/**
 * Da rivedere
 * @author Giosia Pacilli
 */

import it.polimi.ingsw.model.others.Goods;
import java.util.ArrayList;
import java.util.List;


public class CargoBay extends ShipComponent {
    private CargoHoldType type;
    private List<Goods> goods;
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

    //da rivedere - non completo
    public int getCapacity() {
        return capacity;
    }

    //da rivedere - non completo
    public boolean hasFreeSpace() {
        return false;
    }

    //da rivedere - non completo
    public Goods unLoadGoods(int index) {
        return goods.get(index);
    }
}
