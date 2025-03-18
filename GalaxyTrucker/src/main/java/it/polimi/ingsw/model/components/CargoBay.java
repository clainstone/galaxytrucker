package it.polimi.ingsw.model.components;

/**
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
     * Set the 4 Side
     * Set the type
     * Set the capacity
     * Create new array list for goods
     * Set loadType to GOODS
     * @param north
     * @param south
     * @param east
     * @param west
     * @param type
     * @param capacity
     */
    public CargoBay(Side north, Side south, Side east, Side west, CargoHoldType type, int capacity) {
        super(north, south, east, west);
        this.type = type;
        this.capacity = capacity;
        this.goods = new ArrayList<>();
        this.setLoadType(LoadType.GOODS);
    }
}
/*
    MANCANO I METODI DA FARE
 */