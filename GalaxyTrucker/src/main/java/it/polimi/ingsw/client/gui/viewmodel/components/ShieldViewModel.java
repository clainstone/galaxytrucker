package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.ShieldView;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.components.Shield;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;

public class ShieldViewModel extends ShipComponentViewModel {

    private final BooleanProperty active = new SimpleBooleanProperty();
    private final ListProperty<Direction> protectedDirections = new SimpleListProperty<>(FXCollections.observableArrayList());

/*================================CONSTRUCTORS AREA==================================*/
    public ShieldViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public BooleanProperty activeProperty() {
        return active;
    }

    public ListProperty<Direction> protectedDirectionsProperty() {
        return protectedDirections;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
        Shield shieldModel = (Shield) model;
        this.active.set(shieldModel.isActive());
        this.protectedDirections.clear();
        if (shieldModel.getProtectedDirections() != null) {
            this.protectedDirections.addAll(shieldModel.getProtectedDirections());
        }
    }

    @Override
    public ShieldView getView() {
        return new ShieldView(this);
    }

}