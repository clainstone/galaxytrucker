package it.polimi.ingsw.client.gui.panes.componentpool;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ListProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import org.apache.logging.log4j.util.TriConsumer;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;

public class ComponentPoolPane extends StackPane implements ViewLifeCycle {


    private final double SCALING = 0.9;
    private final double COMPONENT_SCALING = 0.05;
    private final double COMPONENT_HEIGHT = 120.0;
    private final double COMPONENT_WIDTH = 100.0;
    private final double ANIMATION_DURATION = 200;
    private final double ANIMATION_SCALE_FACTOR = 1.25;
    private HashMap<String, ComponentPane> components = new HashMap<>();
    private Pane heapOverlay = new Pane();
    private ListProperty<ShipComponentViewModel> uncoveredComponents;
    private ListProperty<ShipComponentViewModel> coveredComponents;
    private ListChangeListener<ShipComponentViewModel> uncoveredComponentsListener;
    private ChangeListener<StatusCode> statusCodeListener;
    private TriConsumer<MouseEvent, ComponentPane, ShipComponentViewModel> onClickCallback;
    private boolean isCoveredComponentPoolPane;

    public ComponentPoolPane(boolean isCoveredComponentPoolPane) {
        this.isCoveredComponentPoolPane = isCoveredComponentPoolPane;
        if (isCoveredComponentPoolPane) {
            coveredComponents = ComponentPoolViewModel.getInstance().coveredTilesProperty();
        } else {
            uncoveredComponents = ComponentPoolViewModel.getInstance().uncoveredTilesProperty();
        }
        heapOverlay.minWidthProperty().bind(this.widthProperty().multiply(SCALING));
        heapOverlay.maxWidthProperty().bind(this.widthProperty().multiply(SCALING));
        heapOverlay.minHeightProperty().bind(this.heightProperty().multiply(SCALING));
        heapOverlay.maxHeightProperty().bind(this.heightProperty().multiply(SCALING));
        this.getChildren().add(heapOverlay);

        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {
        if(!isCoveredComponentPoolPane){
            uncoveredComponents.removeListener(uncoveredComponentsListener);
        }
    }

    @Override
    public void setupBindings() {
        if(!isCoveredComponentPoolPane){
            uncoveredComponentsListener = (ListChangeListener<ShipComponentViewModel>) change -> {
                ArrayList<ShipComponentViewModel> added = new ArrayList<>();
                ArrayList<ShipComponentViewModel> removed = new ArrayList<>();
                while (change.next()) {
                    if (change.wasAdded()) {
                        added.addAll(change.getAddedSubList());
                    }
                    if (change.wasRemoved()) {
                        removed.addAll(change.getRemoved());
                    }
                }

                HashSet<ShipComponentViewModel> addedHashSet = new HashSet<>(added);
                HashSet<ShipComponentViewModel> removedHashSet = new HashSet<>(removed);

                HashSet<ShipComponentViewModel> effectiveAdded = new HashSet<>(addedHashSet);
                effectiveAdded.removeAll(removedHashSet);
                HashSet<ShipComponentViewModel> effectiveRemoved = new HashSet<>(removedHashSet);
                effectiveRemoved.removeAll(addedHashSet);

                for(ShipComponentViewModel addedComponent : effectiveAdded){
                    initializeSingleComponent(addedComponent);
                }
                for(ShipComponentViewModel removedComponent : effectiveRemoved){
                    removeSingleComponent(removedComponent);
                }
            };
            uncoveredComponents.addListener(uncoveredComponentsListener);
        }
    }

    @Override
    public void initialize() {
        onClickCallback = (e, componentPane, shipComponent)->{
            Request request = new Request();
            componentPane.removePane();
            componentPane.setMouseTransparent(true);
            statusCodeListener = (observable, oldValue, newValue) -> {
                if (newValue == StatusCode.BAD_REQUEST) {
                    componentPane.addPane(shipComponent.idProperty().get());
                    if (isCoveredComponentPoolPane) componentPane.showBack();
                    else componentPane.showFront();
                    componentPane.setMouseTransparent(false);
                } else {
                    heapOverlay.getChildren().remove(componentPane);
                    components.remove(shipComponent.idProperty().get());
                    if (isCoveredComponentPoolPane)
                        StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.LEFT);
                    else StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.RIGHT);
                }
                request.getStatusCodeProperty().removeListener(statusCodeListener);
            };
            request.getStatusCodeProperty().addListener(statusCodeListener);
            if (isCoveredComponentPoolPane) CommandGenerator.getInstance().drawCoveredTileCommand(request);
            else
                CommandGenerator.getInstance().drawUncoveredTileCommand(request, componentPane.getComponentId());
        };

        Iterable<ShipComponentViewModel> iterable = null;
        if (isCoveredComponentPoolPane) {
            iterable = coveredComponents;
        } else {
            iterable = uncoveredComponents;
        }
        if (iterable != null && iterable.iterator().hasNext()) {
            for (ShipComponentViewModel shipComponent : iterable) {
                initializeSingleComponent(shipComponent);
            }
        }
    }


    private void initializeSingleComponent(ShipComponentViewModel shipComponent){
        Random random = new Random();
        double randomX = random.nextDouble(1);
        double randomY = random.nextDouble(1);
        int randomAngle = random.nextInt(360);
        ComponentPane componentPane = new ComponentPane(null);
        componentPane.setOnMouseClicked((e)->onClickCallback.accept(e,componentPane,shipComponent));
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(ANIMATION_DURATION), componentPane);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(ANIMATION_DURATION), componentPane);
        AnimationSetter.onEnterAnimation(componentPane, scaleIn, scaleOut, ANIMATION_SCALE_FACTOR);
        AnimationSetter.onExitAnimation(componentPane, scaleOut, scaleIn);
        componentPane.addPaneNoTransition(shipComponent.idProperty().get());
        components.put(shipComponent.idProperty().get(), componentPane);
        componentPane.minWidthProperty().bind(heapOverlay.widthProperty().multiply(COMPONENT_WIDTH / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        componentPane.minHeightProperty().bind(heapOverlay.heightProperty().multiply(COMPONENT_HEIGHT / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        componentPane.maxWidthProperty().bind(heapOverlay.widthProperty().multiply(COMPONENT_WIDTH / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        componentPane.maxHeightProperty().bind(heapOverlay.heightProperty().multiply(COMPONENT_HEIGHT / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        componentPane.translateXProperty().bind(heapOverlay.widthProperty().multiply(randomX));
        componentPane.translateYProperty().bind(heapOverlay.heightProperty().multiply(randomY));
        componentPane.setRotate(randomAngle);
        if (isCoveredComponentPoolPane) componentPane.showBack();
        else componentPane.showFront();
        heapOverlay.getChildren().add(componentPane);
    }

    private void removeSingleComponent(ShipComponentViewModel shipComponent){
        ComponentPane componentPane = components.get(shipComponent.idProperty().get());
        if(componentPane!=null){
            heapOverlay.getChildren().remove(componentPane);
            components.remove(shipComponent.idProperty().get());
        }
    }

}
