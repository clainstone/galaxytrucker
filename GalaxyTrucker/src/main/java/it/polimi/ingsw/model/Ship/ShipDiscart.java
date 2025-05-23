package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.MyLock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;


/**
 * Represents the discard zone of every ship. This class contains discarded components (lost) during the flight, and
 * booked components during the building phase.
 */
public class ShipDiscart implements Serializable, DtoTransformingCloneable {

    private static Logger logger = LogManager.getLogger(ShipDiscart.class);
    private ArrayList<ShipComponent> components;
    private int numOfComponents;
    private final int buildMaxComponents = 2;
    private MyLock lock;

    /**
     * Used by jackson
     */
    public ShipDiscart() {
        lock = new MyLock();
    }
    /**
     * Constructs a new {@code ShipDiscart} instance.
     */
    public ShipDiscart(MyLock lock) {
        this.lock = lock;
        this.numOfComponents = 0;
        this.components = new ArrayList<>();
    }


    /**
     * Returns the Lock instance used by this class for synchronization.
     * @return The Lock object.
     */
    public MyLock getLock() {
        return lock;
    }

    @Override
    public ShipDiscart clone() {
        try{
           ShipDiscart clone = (ShipDiscart) super.clone();
           if(components!=null) clone.components = components.stream().map(ShipComponent::clone).collect(Collectors.toCollection(ArrayList::new));
           clone.numOfComponents = numOfComponents;
           return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException();
        }
    }

    /**
     * Returns the number of components currently in the discard pile.
     * @return The number of components currently in the discard pile.
     */
    public int getNumOfComponents() {
        synchronized (lock) {
            return numOfComponents;
        }
    }
    /**
     * Returns the list of ship components currently in the discard pile.
     * @return An ArrayList of {@link ShipComponent ShipComponent} objects
     * representing the components that have been discarded or booked during the building phase of the game.
     */
    public ArrayList<ShipComponent> getComponents() {
        synchronized (lock) {
            return components;
        }
    }
    /**
     * Adds a single {@code ShipComponent} to the discard pile.
     * This method does not check if the maximum number of components has been reached(2 if in the building phase). The check
     * should be done by the caller.
     * @param component The {@link ShipComponent} to be added to the discard pile.
     */
    public void addComponent(ShipComponent component) {
        synchronized (lock) {
            components.add(component);
            numOfComponents++;
        }
    }
    /**
     * Removes a single {@code ShipComponent} from the discard pile.
     * @param index The index of the component to be removed.
     * @return The {@link ShipComponent} that has been removed from the discard pile.
     */
    public ShipComponent removeComponent(int index) {
        synchronized (lock) {
            numOfComponents--;
            return components.remove(index);
        }
    }

    /**
     * Checks if the number of components has reached the maximum allowed capacity in the building phase of the game(2).
     * @return true if the number of components equals the maximum number of components, false otherwise
     */
    @JsonIgnore
    public Boolean isFull() {
        synchronized (lock) {
            return numOfComponents == buildMaxComponents;
        }
    }
    /**
     * Checks if the discard pile is empty.
     * @return true if the discard pile is empty, false otherwise.
     */
    @JsonIgnore
    public Boolean isEmpty() {
        synchronized (lock) {
            return numOfComponents == 0;
        }
    }

}
