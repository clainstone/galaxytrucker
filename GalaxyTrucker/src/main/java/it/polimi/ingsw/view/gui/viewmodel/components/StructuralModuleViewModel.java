package it.polimi.ingsw.view.gui.viewmodel.components;

import it.polimi.ingsw.model.components.StructuralModule;
import it.polimi.ingsw.model.components.ShipComponent;

public class StructuralModuleViewModel extends ShipComponentViewModel {

    public StructuralModuleViewModel(String imagePath, String id) {
        super(imagePath,id);
    }

    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
    }
}