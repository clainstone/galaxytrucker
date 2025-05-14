package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.components.ShipComponent;

import java.io.Serializable;
import java.util.ArrayList;

@JsonIgnoreProperties(value = {"ship"})
public class ShipDiscart implements Serializable {
    private ArrayList<ShipComponent> components;
    private int numOfComponents;
    private transient Ship ship;
    private final int maxComponents =2;

    /**
     * Used by jackson
     */
    public ShipDiscart() {

    }

    /**
     * Class constructor
     *
     * @param ship reference to the ship of which this class is a part
     */
    public ShipDiscart(Ship ship) {
        this.numOfComponents = 0;
        this.ship = ship;
        this.components = new ArrayList<>();
    }

    public ArrayList<ShipComponent> getComponents() {
        return components;
    }

    public void addComponent(ShipComponent component) {
        components.add(component);
        numOfComponents++;
    }

    /**
     * Checks if the number of components has reached the maximum allowed capacity.
     * @return true if the number of components equals the maximum number of components, false otherwise
     */
    public Boolean isFull() {
        return numOfComponents == maxComponents;
    }

    public Boolean isEmpty() {
        return numOfComponents == 0;
    }

    public int getNumOfComponents() {
        return numOfComponents;
    }


    public synchronized ShipComponent removeComponent(int index) {
        return components.remove(index);
    }
}
