package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.crew.AlienView;
import it.polimi.ingsw.client.gui.panes.crew.HumanView;
import it.polimi.ingsw.client.gui.viewmodel.components.CabinViewModel;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.CrewMember;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ListProperty;
import javafx.scene.layout.Pane;

import java.util.ArrayList;

public class CabinView extends ShipComponentView implements ViewLifeCycle {

    private ListProperty<CrewMember> crewMembers;
    private CabinViewModel model;
    private InvalidationListener invalidationListener;

    public CabinView(CabinViewModel cabinViewModel) {
        super(cabinViewModel);
        model = cabinViewModel;
        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {
        super.dispose();
        crewMembers.removeListener(invalidationListener);
    }

    @Override
    public void setupBindings() {
        invalidationListener = (obs) -> {
            ArrayList<CrewMember> added = new ArrayList<>(crewMembers);
            for (ItemPane itemPane : itemPaneMap.values()) {
                itemPane.replacePane(new Pane());
            }
            for (CrewMember crewMember : added) {
                int index = crewMembers.indexOf(crewMember);
                if (crewMember.isAlien()) {
                    Alien alien = (Alien) crewMember;
                    ItemPane itemPane = getComponent(index);
                    itemPane.replacePane(AlienView.createAlienView(alien.getColor()));
                } else {
                    ItemPane itemPane = getComponent(index);
                    itemPane.replacePane(HumanView.createHumanView());
                }
            }
        };
        crewMembers.addListener(invalidationListener);
    }

    @Override
    public void initialize() {
        crewMembers = model.crewMembersProperty();
        for (CrewMember crewMember : crewMembers) {
            int index = crewMembers.indexOf(crewMember);
            if (crewMember.isAlien()) {
                Alien alien = (Alien) crewMember;
                ItemPane itemPane = getComponent(index);
                itemPane.replacePane(AlienView.createAlienView(alien.getColor()));
            } else {
                ItemPane itemPane = getComponent(index);
                itemPane.replacePane(HumanView.createHumanView());
            }
        }
    }
}
