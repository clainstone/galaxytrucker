package it.polimi.ingsw.client.gui;

/**
 * Interface for ViewModels that can be updated from their underlying POJO Model.
 *
 * @param <POJOType> The type of the Plain Old Java Object (Model) that this LocalModel represents.
 */
public interface ViewModelUpdatableFromPOJO<POJOType> {

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Updates all observable properties of this LocalModel
     * by copying values from the provided POJO Model.
     * This method should be called whenever the POJO Model is received from the server
     * to reflect changes in the UI through bindings.
     * It also handles recursive updates of child ViewModels.
     *
     * @param pojo The POJO Model instance from which to copy the updated values.
     */
    public void updateFromModel(POJOType pojo);

}
