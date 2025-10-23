package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.StructuralModuleView;
import it.polimi.ingsw.model.components.ShipComponent;

public class StructuralModuleViewModel extends ShipComponentViewModel {

/*================================CONSTRUCTORS AREA==================================*/
    public StructuralModuleViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
    }

    @Override
    public StructuralModuleView getView() {
        return new StructuralModuleView(this);
    }

}