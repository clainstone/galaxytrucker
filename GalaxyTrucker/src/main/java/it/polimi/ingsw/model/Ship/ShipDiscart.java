package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.components.ShipComponent;

import java.util.ArrayList;

@JsonIgnoreProperties(value = {"ship"})
public class ShipDiscart {
    private ArrayList<ShipComponent> components;
    private int numOfComponents;
    private Ship ship;

    /**
     * Used by jackson
     */
    public ShipDiscart(){
        this.numOfComponents = 0;
        this.components = new ArrayList<ShipComponent>();
    }

    /**
     * Class constructor
     * @param ship reference to the ship of which this class is a part
     */
    public ShipDiscart(Ship ship){
        this.numOfComponents = 0;
        this.ship = ship;
        this.components = new ArrayList<>();
    }
    public ArrayList<ShipComponent> getComponents(){
        return components;
    }

    public void setAddComponent(ShipComponent component){
        components.add(component);
        numOfComponents++;
    }

    public int getNumOfComponents(){
        return numOfComponents;
    }
}
