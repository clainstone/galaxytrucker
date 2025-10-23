package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.CargoBayView;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.components.CargoHoldType;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.*;
import javafx.collections.FXCollections;

public class CargoBayViewModel extends ShipComponentViewModel {

    private final ObjectProperty<CargoHoldType> type = new SimpleObjectProperty<>();
    private final ListProperty<Goods> goods = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final IntegerProperty capacity = new SimpleIntegerProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public CargoBayViewModel(String imagePath, String id) {
        super(imagePath, id); // Pass null for componentModel as per instruction
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ObjectProperty<CargoHoldType> typeProperty() {
        return type;
    }

    public ListProperty<Goods> goodsProperty() {
        return goods;
    }

    public IntegerProperty capacityProperty() {
        return capacity;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
        CargoBay cargoBayModel = (CargoBay) model;
        this.type.set(cargoBayModel.getCargoHoldType());
        this.capacity.set(cargoBayModel.getCapacity());
        if (cargoBayModel.getGoods() != null) {
            this.goods.setAll(cargoBayModel.getGoods());
        }
    }

    @Override
    public CargoBayView getView() {
        return new CargoBayView(this);
    }

}