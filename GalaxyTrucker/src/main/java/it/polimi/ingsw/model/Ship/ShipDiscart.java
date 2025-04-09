package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.components.ShipComponent;

import java.util.ArrayList;

public class ShipDiscart {
    private ArrayList<ShipComponent> components;
    private int numOfComponents;

    public ShipDiscart(){
        this.numOfComponents = 0;
        this.components = new ArrayList<ShipComponent>();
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
