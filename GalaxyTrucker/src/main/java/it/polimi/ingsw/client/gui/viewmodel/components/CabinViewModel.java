package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.panes.component.CabinView;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.ShipComponent;
import javafx.beans.property.*;
import javafx.collections.FXCollections;

public class CabinViewModel extends ShipComponentViewModel {

    private final BooleanProperty isStarter = new SimpleBooleanProperty();
    private final ObjectProperty<RocketColor> starterColor = new SimpleObjectProperty<>();
    private final ListProperty<CrewMember> crewMembers = new SimpleListProperty<>(FXCollections.observableArrayList());


/*================================CONSTRUCTORS AREA==================================*/
    public CabinViewModel(String imagePath, String id) {
        super(imagePath, id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public BooleanProperty isStarterProperty() {
        return isStarter;
    }

    public ObjectProperty<RocketColor> starterColorProperty() {
        return starterColor;
    }

    public ListProperty<CrewMember> crewMembersProperty() {
        return crewMembers;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent model) {
        super.updateFromModel(model);
        Cabin cabinModel = (Cabin) model;
        this.isStarter.set(cabinModel.getIsStarter());
        this.starterColor.set(cabinModel.getStarterColor());

        // Clear existing crew members and add all from the model's list to ensure reactivity.
        this.crewMembers.clear();
        if (cabinModel.getCrewMembers() != null) {
            this.crewMembers.addAll(cabinModel.getCrewMembers());
        }
    }

    @Override
    public CabinView getView() {
        return new CabinView(this);
    }
}