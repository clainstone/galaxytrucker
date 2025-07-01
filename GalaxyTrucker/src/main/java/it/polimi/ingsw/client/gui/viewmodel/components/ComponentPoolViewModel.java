package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.ShipComponentView;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class ComponentPoolViewModel  {
    private static final Logger logger = LogManager.getLogger(ComponentPoolViewModel.class);
    private static ComponentPoolViewModel instance;

    private final ListProperty<ShipComponentViewModel> coveredTiles = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ListProperty<ShipComponentViewModel> uncoveredTiles = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final Map<String, ShipComponentViewModel> componentViewModelRegistry = new HashMap<>();
    private final HashMap<String, ShipComponent> cachedShipComponents = new HashMap<>();
    private final HashMap<String, ShipComponentView> shipComponentViewsMap = new HashMap<>();

    private ComponentPoolViewModel(){
        initializeMappings();
        createShipComponentView();
    }

    private void createShipComponentView(){
        for(ShipComponentViewModel shipComponentViewModel : componentViewModelRegistry.values()){
            shipComponentViewsMap.put(shipComponentViewModel.idProperty().get(), shipComponentViewModel.getView());
        }
    }

    public ListProperty<ShipComponentViewModel> coveredTilesProperty() {
        return coveredTiles;
    }

    public ListProperty<ShipComponentViewModel> uncoveredTilesProperty() {
        return uncoveredTiles;
    }

    public static ComponentPoolViewModel getInstance(){
        if(instance==null){
            instance = new ComponentPoolViewModel();
        }
        return instance;
    }

    public ShipComponentView getViewById(String id){
        return shipComponentViewsMap.get(id);
    }

    public void updateFromModel(ComponentPool model) {

        //Update componets registry
        //updateComponentRegistry(model);

        // Update the covered tiles
        updateObservableList(coveredTiles, model.getCoveredTiles());

        // Update the uncovered tiles
        updateObservableList(uncoveredTiles, model.getUncoveredTiles());


    }

    public void reset(){
        componentViewModelRegistry.clear();
        coveredTiles.clear();
        uncoveredTiles.clear();
        instance=null;
    }

    /**
     * Helper method to update an observable list of ShipComponentViewModels based on a list of ShipComponent models.
     * It reuses existing ViewModels or creates new ones as needed.
     *
     * @param observableList The target observable list of ViewModels to update.
     * @param modelList      The source list of ShipComponent models.
     */
    private void updateObservableList(ObservableList<ShipComponentViewModel> observableList, Iterable<ShipComponent> modelList) {

        // Create a temporary list to hold the ViewModels that should be in the observableList
        ObservableList<ShipComponentViewModel> newViewModels = FXCollections.observableArrayList();

        // Populate the temporary list with up-to-date ViewModels
        if (modelList != null) {
            for (ShipComponent model : modelList) {
                if (model.getId() != null) { // Ensure the model has an ID for proper lookup
                    ShipComponentViewModel vm = getViewModel(model);
                    newViewModels.add(vm);
                }
            }
        }
        //Updates the observable list with the new client models.
        observableList.setAll(newViewModels);
    }


    /**
     * Retrieves an existing ShipComponentViewModel from the registry.

     * @param model The ShipComponent model for which to get or create a LocalModel.
     * @return The corresponding ShipComponentViewModel instance updated with the model's properties.
     */
    public ShipComponentViewModel getViewModel(ShipComponent model) {
        String id = model.getId();
        ShipComponent shipComponent = cachedShipComponents.get(id);
        if(shipComponent!=null){
            cachedShipComponents.remove(id);
            componentViewModelRegistry.get(id).updateFromModel(shipComponent);
        }
        return componentViewModelRegistry.get(id);



        /*

        ShipComponentViewModel vm = componentViewModelRegistry.get(id);
        return vm;

         */
    }

    private ShipComponentViewModel getViewModel(String id){
        ShipComponent shipComponent = cachedShipComponents.get(id);
        if(shipComponent!=null){
            cachedShipComponents.remove(id);
            componentViewModelRegistry.get(id).updateFromModel(shipComponent);
        }
        return componentViewModelRegistry.get(id);
    }

    /**
     * Updates the cached ship components with the provided ShipComponent.
     * If the specified component is not null, it is added to the cache
     * using its ID as the key.
     *
     * @param component The ShipComponent to be updated and cached. If null,
     *                  no action is taken.
     */
    public void addToCache(ShipComponent component){
       if(component!=null){
           cachedShipComponents.put(component.getId(), component);
           //componentViewModelRegistry.get(component.getId()).updateFromModel(component);
       }
    }

    /**
     * Loads images paths and saves them in the viewModel
     */
    public void initializeMappings() {
        final String basePath = "/graphic/tiles";
        final String prefix = "/GT-new_tiles_16_for web";
        final String suffix = ".jpg";
        final int maxTiles = 156;

        final int alien_low = 137;
        final int alien_high = 148;

        final int battery_low = 1;
        final int battery_high = 17;

        final int cabin_low = 35;
        final int cabin_high = 51;

        final int cargo_bay_low = 18;
        final int cargo_bay_high = 32;

        final int red_cargo_bay_low = 62;
        final int red_cargo_bay_high = 70;

        final int cannon_low = 101;
        final int cannon_high = 136;

        final int engine_low = 71;
        final int engine_high = 100;

        final int shield_low = 149;
        final int shield_high = 156;

        final int red_starter = 52;
        final int blue_starter = 33;
        final int green_starter = 34;
        final int yellow_starter = 61;

        final int structural_low = 53;
        final int structural_high = 60;


        int index = 1;

        for (index = 1; index <= maxTiles; index++) {
            String indexString = Integer.toString(index);
            String path = basePath + prefix + index + suffix;
            if (index >= alien_low && index <= alien_high) {
                componentViewModelRegistry.put(indexString, new AlienModuleViewModel(path, indexString));
            } else if (index >= battery_low && index <= battery_high) {
                componentViewModelRegistry.put(indexString, new BatteryContainerViewModel(path, indexString));
            } else if (index >= cabin_low && index <= cabin_high) {
                componentViewModelRegistry.put(indexString, new CabinViewModel(path, indexString));
            } else if (index >= cargo_bay_low && index <= cargo_bay_high) {
                componentViewModelRegistry.put(indexString, new CargoBayViewModel(path, indexString));
            } else if (index >= red_cargo_bay_low && index <= red_cargo_bay_high) {
                componentViewModelRegistry.put(indexString, new CargoBayViewModel(path, indexString));
            } else if (index >= cannon_low && index <= cannon_high) {
                componentViewModelRegistry.put(indexString, new CannonViewModel(path, indexString));
            } else if (index >= engine_low && index <= engine_high) {
                componentViewModelRegistry.put(indexString, new EngineViewModel(path, indexString));
            } else if (index == red_starter || index == yellow_starter || index == green_starter || index == blue_starter) {
                componentViewModelRegistry.put(indexString, new CabinViewModel(path, indexString));
            } else if (index >= structural_low && index <= structural_high) {
                componentViewModelRegistry.put(indexString, new StructuralModuleViewModel(path, indexString));
            } else {
                componentViewModelRegistry.put(indexString, new ShieldViewModel(path, indexString));
            }


        }

    }
}
