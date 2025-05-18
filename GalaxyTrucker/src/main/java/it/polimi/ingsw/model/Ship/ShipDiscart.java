package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.components.ShipComponent;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.locks.Lock;


public class ShipDiscart implements Serializable {
    private ArrayList<ShipComponent> components;
    private int numOfComponents;
    private final int maxComponents=2;

    private Lock LOCK;

    /**
     * Used by jackson
     */
    public ShipDiscart() {}

    /**
     * Class constructor
     *
     * @param lock synchronization method used in this class
     */
    public ShipDiscart(Lock lock) {
        this.LOCK = lock;
        this.numOfComponents = 0;
        this.components = new ArrayList<>();
    }

    public ArrayList<ShipComponent> getComponents() {
        synchronized (LOCK) {
            return components;
        }
    }

    public void addComponent(ShipComponent component) {
        synchronized (LOCK) {
            components.add(component);
            numOfComponents++;
        }
    }

    /**
     * Checks if the number of components has reached the maximum allowed capacity.
     * @return true if the number of components equals the maximum number of components, false otherwise
     */
    public Boolean isFull() {
        synchronized (LOCK) {
            return numOfComponents == maxComponents;
        }
    }

    public Boolean isEmpty() {
        synchronized (LOCK) {
            return numOfComponents == 0;
        }
    }

    public int getNumOfComponents() {
        synchronized (LOCK) {
            return numOfComponents;
        }
    }


    public ShipComponent removeComponent(int index) {
        synchronized (LOCK) {
            return components.remove(index);
        }
    }

    public int getMaxComponents(){
        synchronized (LOCK) {
            return maxComponents;
        }
    }
}
