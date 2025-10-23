package it.polimi.ingsw.client.gui.panes;

/**
 * Interface representing the lifecycle of a view in the application.
 * This interface defines methods that allow views to initialize, bind to data
 * sources, and clean up resources when they are no longer needed.
 */
public interface ViewLifeCycle {

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Releases all resources and listeners associated with this object in order
     * to clean up and free memory.
     */
    public void dispose();

    /**
     * Establishes bindings between view properties and underlying data models.
     */
    public void setupBindings();

    /**
     * Performs the initialization of this object by setting up internal state
     * or properties required for its operation.
     */
    public void initialize();
}
