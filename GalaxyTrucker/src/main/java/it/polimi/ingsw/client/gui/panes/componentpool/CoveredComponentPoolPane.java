package it.polimi.ingsw.client.gui.panes.componentpool;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.MyDataFormats;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.stagemanager.StageNames;
import it.polimi.ingsw.client.gui.utils.DragAndDropUtils;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ListProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Random;

public class CoveredComponentPoolPane extends StackPane implements ViewLifeCycle {

    private final double SCALING = 0.9;
    private final double COMPONENT_SCALING = 0.05;
    private final double COMPONENT_HEIGHT = 120.0;
    private final double COMPONENT_WIDTH = 100.0;
    private final double ANIMATION_DURATION = 200;
    private final double ANIMATION_SCALE_FACTOR = 1.25;
    private HashMap<String, ComponentPane> components = new HashMap<>();
    private Pane heapOverlay = new Pane();
    private ListProperty<ShipComponentViewModel> coveredComponents;
    private ListChangeListener<ShipComponentViewModel> coveredComponentsListener;
    private ChangeListener<StatusCode> statusCodeListener;


    public CoveredComponentPoolPane() {
        coveredComponents = ComponentPoolViewModel.getInstance().coveredTilesProperty();
        heapOverlay.minWidthProperty().bind(this.widthProperty().multiply(SCALING));
        heapOverlay.maxWidthProperty().bind(this.widthProperty().multiply(SCALING));
        heapOverlay.minHeightProperty().bind(this.heightProperty().multiply(SCALING));
        heapOverlay.maxHeightProperty().bind(this.heightProperty().multiply(SCALING));
        this.getChildren().add(heapOverlay);

        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {}

    @Override
    public void setupBindings() {}

    @Override
    public void initialize() {
        if (coveredComponents.get() != null && !coveredComponents.get().isEmpty()) {
            for (ShipComponentViewModel shipComponent : coveredComponents.get()) {
                Random random = new Random();
                double randomX = random.nextDouble(1);
                double randomY = random.nextDouble(1);
                int randomAngle = random.nextInt(360);
                ComponentPane componentPane = new ComponentPane(null);
                componentPane.setOnMouseClicked(event -> {
                    Request request = new Request();
                    componentPane.removePane();
                    componentPane.setMouseTransparent(true);
                    statusCodeListener = (observable, oldValue, newValue) -> {
                        if(newValue==StatusCode.BAD_REQUEST){
                            componentPane.addPane(shipComponent.idProperty().get());
                            componentPane.showBack();
                            componentPane.setMouseTransparent(false);
                        }
                        else{
                            heapOverlay.getChildren().remove(componentPane);
                            components.remove(shipComponent.idProperty().get());
                            StageManager.getInstance().showStage(StageNames.MY_SHIP_STAGE, Direction.LEFT);
                        }
                        request.getStatusCodeProperty().removeListener(statusCodeListener);
                    };
                    request.getStatusCodeProperty().addListener(statusCodeListener);
                    CommandGenerator.getInstance().drawCoveredTileCommand(request);
                });

                ScaleTransition scaleIn = new ScaleTransition(Duration.millis(ANIMATION_DURATION), componentPane);
                ScaleTransition scaleOut = new ScaleTransition(Duration.millis(ANIMATION_DURATION), componentPane);
                AnimationSetter.onEnterAnimation(componentPane,scaleIn,scaleOut, ANIMATION_SCALE_FACTOR);
                AnimationSetter.onExitAnimation(componentPane, scaleOut, scaleIn);

                componentPane.addPaneNoTransition(shipComponent.idProperty().get());
                components.put(shipComponent.idProperty().get(), componentPane);
                componentPane.minWidthProperty().bind(heapOverlay.widthProperty().multiply(COMPONENT_WIDTH / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
                componentPane.minHeightProperty().bind(heapOverlay.heightProperty().multiply(COMPONENT_HEIGHT /AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
                componentPane.maxWidthProperty().bind(heapOverlay.widthProperty().multiply(COMPONENT_WIDTH /AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
                componentPane.maxHeightProperty().bind(heapOverlay.heightProperty().multiply(COMPONENT_HEIGHT /AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
                componentPane.translateXProperty().bind(heapOverlay.widthProperty().multiply(randomX));
                componentPane.translateYProperty().bind(heapOverlay.heightProperty().multiply(randomY));
                componentPane.setRotate(randomAngle);
                componentPane.showBack();
                heapOverlay.getChildren().add(componentPane);
            }
        }
    }
}
