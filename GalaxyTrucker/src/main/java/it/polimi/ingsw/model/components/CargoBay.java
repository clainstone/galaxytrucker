package it.polimi.ingsw.model.components;
import it.polimi.ingsw.model.others.Goods;

import java.util.ArrayList;
import java.util.List;


public class CargoBay extends ShipComponent {
    private CargoHoldType type;
    private List<Goods> goods;
    private int capacity;

    public CargoBay(Side north, Side south, Side east, Side west, CargoHoldType type, int capacity) {
        super(north, south, east, west);
        this.type = type;
        this.capacity = capacity;
        this.goods = new ArrayList<>();
        super.setLoadType(LoadType.GOODS);
    }
}
/*
* ANCORA DA REVISIONARE
*/