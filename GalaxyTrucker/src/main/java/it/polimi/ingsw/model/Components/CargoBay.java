package it.polimi.ingsw.model.Components;

/**
 * @author Giosia Pacilli
 */

import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;

import java.util.ArrayList;

public class CargoBay extends ShipComponent {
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
    public CargoBay(){}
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
     *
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
    public boolean isSpecialCargo(){
        return type == CargoHoldType.SPECIAL;
    }

    public boolean hasFreeSpace() {
        return this.goods.size() <= this.capacity;
    }
    public boolean addGoods(Goods good) {
        if(!hasFreeSpace()){
            return false;
        }
        if (!isSpecialCargo() && good.getColor() == GoodsColor.RED) {
            return false;
        }
        this.goods.add(good);
        return true;
    }
    public boolean removeGoods(Goods good) {
        return goods.remove(good);
    }
}
