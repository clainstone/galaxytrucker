package it.polimi.ingsw.model.components;

/**
 * Da rivedere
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
     * Default constructor
     */
    public CargoBay(){}

    public int getCapacity() {
        return capacity;
    }

    //da rivedere - non completo
    public boolean hasFreeSpace() {
        return false;
    }

    //da rivedere - non completo
    public ArrayList<Goods> getGoods() {
        try{
            return new ArrayList<>(goods);
        }
        catch(NullPointerException e){
            return null;
        }
    }

    public void setGoods(ArrayList<Goods> goods) {
        this.goods = new ArrayList<>(goods);
    }

    public void setType(String type) {
        this.type = CargoHoldType.valueOf(type);
    }
/*
    public void setCapacity(String capacity) {
        this.capacity = Integer.parseInt(capacity);
    }*/




    /**
     * Retrieves the cargo hold type of the CargoBay.
     * @return the CargoHoldType representing the type of the cargo hold
     */
    public CargoHoldType getCargoHoldType() {
        return type;
    }
}
