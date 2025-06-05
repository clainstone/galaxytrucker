package it.polimi.ingsw.view.gui;

/**
 * Interface for ViewModels that can be updated from their underlying POJO Model.
 *
 * @param <POJOType> The type of the Plain Old Java Object (Model) that this ViewModel represents.
 */
public interface ViewModelUpdatableFromPOJO<POJOType> {

    /**
     * Updates all observable properties of this ViewModel
     * by copying values from the provided POJO Model.
     * This method should be called whenever the POJO Model is received from the server
     * to reflect changes in the UI through bindings.
     * It also handles recursive updates of child ViewModels.
     * @param pojo The POJO Model instance from which to copy the updated values.
     */
   public void updateFromModel(POJOType pojo);

    /**
     * Returns the reference to the POJO Model object that this ViewModel is wrapping.
     * This is useful for the ViewModelUpdater to access the underlying POJO Model
     * and for helper methods to compare POJO references or IDs.
     * @return The instance of the POJO Model associated with this ViewModel.
     */
    POJOType getPOJOModel();
}
