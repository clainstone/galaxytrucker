package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.ship.ShipGridViewModel;
import it.polimi.ingsw.model.components.Coordinates;
import javafx.beans.property.ListProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class ShipGridPane extends GridPane implements ViewLifeCycle {
    private static final Logger logger = LogManager.getLogger(ShipGridPane.class);
    private final int SHIP_MAX_WIDTH = 7;
    private final int SHIP_MAX_HEIGHT = 5;
    private final double CELL_WIDTH = 120.0;
    private final double CELL_HEIGHT = 120.0;
    private final double MARGIN_V = 32.0;
    private final double MARGIN_H = 37.0;
    private ShipGridViewModel model;
    private ListProperty<ShipComponentViewModel> shipComponents;
    private ListChangeListener<ShipComponentViewModel> shipComponentsListener;
    private HashMap<Coordinates, ComponentPane> componentsMap = new HashMap<>();
    private String nickname;

    public ShipGridPane(String nickname) {
        this.nickname = nickname;
        this.hgapProperty().bind(this.widthProperty().multiply(4.0 / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        this.vgapProperty().bind(this.heightProperty().multiply(3.0 / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        this.setPadding(new Insets(0));

        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {
        shipComponents.removeListener(shipComponentsListener);
    }

    @Override
    public void setupBindings() {
        shipComponentsListener = (c) -> {
            ArrayList<ShipComponentViewModel> added = new ArrayList<>();
            ArrayList<ShipComponentViewModel> removed = new ArrayList<>();
            while (c.next()) {
                if (c.wasAdded()) {
                    added.addAll(c.getAddedSubList());
                    added.forEach(comp->logger.warn("Adding component " + comp.idProperty().get() + " at " + comp.coordinatesProperty().get()));
                }
                if (c.wasRemoved()) {
                    removed.addAll(c.getRemoved());
                    removed.forEach(comp->logger.warn("Removing component " + comp.idProperty().get() + " at " + comp.coordinatesProperty().get()));
                }
            }
            HashSet<ShipComponentViewModel> addedHashSet = new HashSet<>(added);
            HashSet<ShipComponentViewModel> removedHashSet = new HashSet<>(removed);

            HashSet<ShipComponentViewModel> effectiveAdded = new HashSet<>(addedHashSet);
            effectiveAdded.removeAll(removedHashSet);

            HashSet<ShipComponentViewModel> effectiveRemoved = new HashSet<>(removedHashSet);
            effectiveRemoved.removeAll(addedHashSet);

            for (ShipComponentViewModel shipComponent : effectiveAdded) {
                Coordinates coordinates = shipComponent.coordinatesProperty().get();
                if (coordinates != null) {
                    componentsMap.get(coordinates).addPane(shipComponent.idProperty().get());
                }
            }
            for (ShipComponentViewModel shipComponent : effectiveRemoved) {
                ComponentPoolViewModel componentPoolViewModel = ComponentPoolViewModel.getInstance();
                LocalModel localModel = LocalModel.getInstance();
                Coordinates coordinates = shipComponent.coordinatesProperty().get();
                logger.warn("Removing component " + shipComponent.idProperty().get());
                if (coordinates != null) {
                    componentsMap.get(coordinates).removePane();
                }
            }
        };
        shipComponents.addListener(shipComponentsListener);
    }

    @Override
    public void initialize() {
        model = GameViewModel.getInstance().getShipViewModel(nickname).observableGridProperty().get();
        shipComponents = model.tilesProperty();
        createComponentPane();
        for (ShipComponentViewModel shipComponent : shipComponents) {
            Coordinates coordinates = shipComponent.coordinatesProperty().get();
            if (coordinates != null)
                componentsMap.get(coordinates).addPaneNoTransition(shipComponent.idProperty().get());
        }
    }

    private void createComponentPane() {
        for (int i = 0; i < SHIP_MAX_HEIGHT; i++) {
            for (int j = 0; j < SHIP_MAX_WIDTH; j++) {
                ComponentPane componentPane = new ComponentPane(new Coordinates(j, i));
                componentPane.setStyle("-fx-border-width: 2; -fx-border-color: red;");
                componentPane.minWidthProperty().bind(widthProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - MARGIN_H * 2)));
                componentPane.maxWidthProperty().bind(widthProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - MARGIN_H * 2)));
                componentPane.minHeightProperty().bind(heightProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - MARGIN_V * 2)));
                componentPane.maxHeightProperty().bind(heightProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - MARGIN_V * 2)));
                componentsMap.put(new Coordinates(j, i), componentPane);
                this.add(componentPane, j, i);
            }
        }
    }
}
