package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;

import java.io.Serializable;
import java.util.ArrayList;

public class CargoBay extends ShipComponent implements Serializable {
    /**
     * This attribute is used to specify if this is the red cargo bay or the normal one
     */
    @JsonProperty("type")
    private CargoHoldType type;
    private ArrayList<Goods> goods = new ArrayList<>();
    private int capacity;

    /**
     * Default constructor
     */
    public CargoBay() {
    }

    public CargoBay(Side north, Side south, Side east, Side west, CargoHoldType type, int capacity) {
        super(north, south, east, west);
        this.type = type;
        this.capacity = capacity;
        this.goods = new ArrayList<>();
        this.setLoadType(LoadType.GOODS);
    }

    public int getCapacity() {
        return this.capacity;
    }

    /**
     * @param capacity 1-X-3 if NORMAL, 1-X-2 SPECIAL
     */
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public ArrayList<Goods> getGoods() {
        return this.goods;
    }

    public void setGoods(ArrayList<Goods> goods) {
        this.goods = new ArrayList<>(goods);
    }

    public CargoHoldType getCargoHoldType() {
        return type;
    }

    public void setCargoHoldType(CargoHoldType type) {
        this.type = type;
    }

    public boolean isSpecialCargo() {
        return type == CargoHoldType.SPECIAL;
    }

    public boolean hasFreeSpace() {
        return this.goods.size() < this.capacity;
    }

    public boolean isEmpty(){return this.goods.isEmpty();}

    public void addGoods(Goods good) throws BusyException {
        if((goods.size() < this.capacity)){
            this.goods.add(good);
        }
        else throw new BusyException("This cargo bay is full");
    }

    public Goods removeGoods(int index) throws IndexOutOfBoundsException {
      return goods.remove(index);
    }

    public Goods getGood(int index) throws IndexOutOfBoundsException {
        return goods.get(index);
    }

    public Goods removeGood(int index) throws IndexOutOfBoundsException {
        return goods.remove(index);
    }

    /**
     * Resets the state of the cargo bay by clearing its contents.
     */
    public void reset(){
        this.goods = new ArrayList<>();
    }

}
