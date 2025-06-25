package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.model.components.Coordinates;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

public class ComponentPane extends StackPane {

    private static final Logger logger = LogManager.getLogger(ComponentPane.class);

    private final int TRANSITION_DURATION = 400;
    private int x;
    private int y;
    private boolean isEmpty;
    private boolean dragAndDropActive;
    private String id;
    private Consumer<MouseEvent> onDragDetected;
    private Consumer<DragEvent> onDragOver;
    private Consumer<DragEvent> onDragDropped;
    private Consumer<DragEvent> onDragDone;
    private final BooleanProperty needToBeRemoved = new SimpleBooleanProperty(false);

    public ComponentPane(Coordinates coordinates) {
        if (coordinates != null) {
            this.x = coordinates.getX();
            this.y = coordinates.getY();
        }
        dragAndDropActive = false;
        this.setOnDragDetected((e) -> {
            if (onDragDetected != null && dragAndDropActive) onDragDetected.accept(e);
        });

        this.setOnDragOver((e) -> {
            if (onDragOver != null && dragAndDropActive) onDragOver.accept(e);
        });

        this.setOnDragDropped((e) -> {
            if (onDragDropped != null && dragAndDropActive) onDragDropped.accept(e);
        });

        this.setOnDragDone((e) -> {
            if (onDragDone != null && dragAndDropActive) onDragDone.accept(e);
        });
    }

    public void addPane(String componentId) {
        this.id=componentId;
        Pane pane = ComponentPoolViewModel.getInstance().getViewById(componentId);
        if (pane != null && !this.getChildren().contains(pane)) {
            FadeTransition fadeOut;
            ParallelTransition parallelTransition;
            this.setMouseTransparent(true);
            this.setPickOnBounds(false);
            pane.minWidthProperty().bind(this.widthProperty());
            pane.minHeightProperty().bind(this.heightProperty());
            pane.maxWidthProperty().bind(this.widthProperty());
            pane.maxHeightProperty().bind(this.heightProperty());
            pane.setOpacity(0);
            Pane lastPane;
            if (!this.getChildren().isEmpty()) lastPane = (Pane) this.getChildren().getFirst();
            else lastPane = null;
            this.getChildren().add(pane);
            FadeTransition fadeIn = AnimationSetter.getFadeInTransition(pane, TRANSITION_DURATION);
            if (lastPane != null) fadeOut = AnimationSetter.getFadeOutTransition(lastPane, TRANSITION_DURATION);
            else fadeOut = null;
            if (lastPane != null) parallelTransition = new ParallelTransition(fadeIn, fadeOut);
            else parallelTransition = new ParallelTransition(fadeIn);
            parallelTransition.setOnFinished(event -> {
                if (lastPane != null && this.getChildren().contains(lastPane)) {
                    lastPane.setVisible(false);
                    this.getChildren().remove(lastPane);
                }
                this.setMouseTransparent(false);
                this.setPickOnBounds(true);
                logger.info("Size COMPONENTPANEd: "+this.getChildren().size());
            });
            parallelTransition.play();
        } else {
            logger.error("Component not found: " + componentId);
        }
    }

    public void addPaneNoTransition(String componentId) {
        this.id=componentId;
        Pane pane = ComponentPoolViewModel.getInstance().getViewById(componentId);
        if (pane != null) {
            pane.minWidthProperty().bind(this.widthProperty());
            pane.minHeightProperty().bind(this.heightProperty());
            pane.maxWidthProperty().bind(this.widthProperty());
            pane.maxHeightProperty().bind(this.heightProperty());
            this.getChildren().add(pane);
        }
    }

    public void removePane() {
        ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
        shipComponentView.dispose();
        this.getChildren().clear();
    }

    public void hidePane() {
        this.setOpacity(0);
        this.setMouseTransparent(true);
    }

    public void showPane() {
        this.setOpacity(1);
        this.setMouseTransparent(false);
    }

    public Coordinates getCoordinates() {
        return new Coordinates(x, y);
    }

    public void setDragAndDropActive(boolean dragAndDropActive) {
        this.dragAndDropActive = dragAndDropActive;
    }

    public void showBack() {
        if (!this.getChildren().isEmpty()) {
            ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
            shipComponentView.showBack();
        }
    }

    public void showFront() {
        if (!this.getChildren().isEmpty()) {
            ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
            shipComponentView.showFront();
        }
    }

    public String getComponentId(){
        return id;
    }

    public BooleanProperty needToBeRemovedProperty() {
        return needToBeRemoved;
    }

    public void setNeedToBeRemoved(boolean bool) {
        needToBeRemovedProperty().set(bool);
    }

    public boolean isEmpty(){
        return this.getChildren().isEmpty();
    }
}
