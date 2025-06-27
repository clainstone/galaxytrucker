package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.crew.AlienView;
import it.polimi.ingsw.client.gui.panes.crew.HumanView;
import it.polimi.ingsw.client.gui.viewmodel.components.CabinViewModel;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ListProperty;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.Pane;

import java.util.ArrayList;

public class CabinView extends ShipComponentView implements ViewLifeCycle {

    private ListProperty<CrewMember> crewMembers;
    private CabinViewModel model;
    private ListChangeListener<CrewMember> listChangeListener;

    public CabinView(CabinViewModel cabinViewModel) {
        super(cabinViewModel);
        model = cabinViewModel;
        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {
        super.dispose();
        crewMembers.removeListener(listChangeListener);
    }

    @Override
    public void setupBindings() {
        listChangeListener = (c) -> {
            //while (c.next()) {}
            Platform.runLater(()->{
                ArrayList<CrewMember> added = new ArrayList<>(crewMembers);
                this.setMouseTransparent(true);
                for (int i = 0; i < itemPaneMap.size(); i++) {
                    ItemPane itemPane = getComponent(i);
                    if (i < added.size()) {
                        CrewMember crewMember = added.get(i);
                        if (crewMember.isAlien()) {
                            Alien alien = (Alien) crewMember;
                            if(alien.getColor()== AlienColor.PURPLE) {
                                itemPane.replacePane(ItemPaneType.PURPLE_ALIEN);
                            }
                            else{
                                itemPane.replacePane(ItemPaneType.BROWN_ALIEN);
                            }
                        }
                        else itemPane.replacePane(ItemPaneType.HUMAN);
                    }
                    else itemPane.clear();
                }
                this.setMouseTransparent(false);
            });

        };
        crewMembers.addListener(listChangeListener);
    }

    @Override
    public void initialize() {
        crewMembers = model.crewMembersProperty();
        for (CrewMember crewMember : crewMembers) {
            int index = crewMembers.indexOf(crewMember);
            if (crewMember.isAlien()) {
                Alien alien = (Alien) crewMember;
                ItemPane itemPane = getComponent(index);
                if(alien.getColor()== AlienColor.PURPLE) {
                    itemPane.replacePane(ItemPaneType.PURPLE_ALIEN);
                }
                else {
                    itemPane.replacePane(ItemPaneType.BROWN_ALIEN);
                }
            } else {
                ItemPane itemPane = getComponent(index);
                itemPane.replacePane(ItemPaneType.HUMAN);
            }
        }
    }
}
