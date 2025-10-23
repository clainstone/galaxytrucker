package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.components.ShipComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Collectors;


/**
 * Represents the discard zone of every ship. This class contains discarded components (lost) during the flight, and
 * booked components during the building phase.
 */
public class ShipDiscard implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static Logger logger = LogManager.getLogger(ShipDiscard.class);
    private final int buildMaxComponents = 2;
    private ArrayList<ShipComponent> components;
    private int numOfComponents;


/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Constructs a new {@code ShipDiscard} instance.
     */
    public ShipDiscard() {
        this.numOfComponents = 0;
        this.components = new ArrayList<>();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Adds a single {@code ShipComponent} to the discard pile.
     * This method does not check if the maximum number of components has been reached(2 if in the building phase). The check
     * should be done by the caller.
     *
     * @param component The {@link ShipComponent} to be added to the discard pile.
     */
    public void addComponent(ShipComponent component) {
        components.add(component);
        numOfComponents++;
    }

    /**
     * Removes a {@code ShipComponent} from the discard pile based on the provided ID.
     * If a component with the matching ID is found, it is removed from the list of components
     * and returned. If no matching component is found, an exception is thrown.
     *
     * @param id The unique identifier of the {@code ShipComponent} to be removed.
     * @return The removed {@code ShipComponent} associated with the specified ID.
     * @throws InvalidIndexException If there is no component with the specified ID in the discard pile.
     */
    public ShipComponent removeComponent(String id) throws InvalidIndexException {
        ShipComponent component = null;
        for (ShipComponent c : components) {
            if (c.getId().equals(id)) {
                component = c;
                break;
            }
        }
        if (component != null) {
            numOfComponents--;
            components.remove(component);
            return component;
        } else {
            throw new InvalidIndexException("This index component doesn't exists in your ship discard");
        }
    }

    /**
     * Checks if the number of components has reached the maximum allowed capacity in the building phase of the game(2).
     *
     * @return true if the number of components equals the maximum number of components, false otherwise
     */
    @JsonIgnore
    public Boolean isFull() {
        return numOfComponents == buildMaxComponents;

    }

    /**
     * Checks if the discard pile is empty.
     *
     * @return true if the discard pile is empty, false otherwise.
     */
    @JsonIgnore
    public Boolean isEmpty() {
        return numOfComponents == 0;

    }

/*================================GETTERS AREA==================================*/
    /**
     * Returns the number of components currently in the discard pile.
     *
     * @return The number of components currently in the discard pile.
     */
    public int getNumOfComponents() {
        return numOfComponents;
    }

    /**
     * Returns the list of ship components currently in the discard pile.
     *
     * @return An ArrayList of {@link ShipComponent ShipComponent} objects
     * representing the components that have been discarded or booked during the building phase of the game.
     */
    public ArrayList<ShipComponent> getComponents() {
        return components;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public ShipDiscard clone() {
        try {
            ShipDiscard clone = (ShipDiscard) super.clone();
            if (components != null)
                clone.components = components.stream().map(ShipComponent::clone).collect(Collectors.toCollection(ArrayList::new));
            clone.numOfComponents = numOfComponents;
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException();
        }
    }

}
