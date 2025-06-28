package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import it.polimi.ingsw.model.components.Coordinates;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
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
    private String id;
    private final BooleanProperty needToBeRemoved = new SimpleBooleanProperty(false);

    public ComponentPane(Coordinates coordinates) {
        if (coordinates != null) {
            this.x = coordinates.getX();
            this.y = coordinates.getY();
        }
    }

    public void replacePane(String componentId) {
        this.id=componentId;
        Pane pane = ComponentPoolViewModel.getInstance().getViewById(componentId);
        if (pane != null && !this.getChildren().contains(pane)) {
            pane.minWidthProperty().bind(this.widthProperty());
            pane.minHeightProperty().bind(this.heightProperty());
            pane.maxWidthProperty().bind(this.widthProperty());
            pane.maxHeightProperty().bind(this.heightProperty());
            this.getChildren().clear();
            this.getChildren().add(pane);
        } else {
            logger.error("Component not found: " + componentId);
        }
    }

    public void removePane() {
        if (!this.getChildren().isEmpty()) {
            ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
            shipComponentView.dispose();
            this.getChildren().clear();
        }
    }


    public Coordinates getCoordinates() {
        return new Coordinates(x, y);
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


    public boolean isEmpty(){
        return this.getChildren().isEmpty();
    }

    public void setOnMouseClickedItemPanes(Consumer<ShipComponentView> callback){
        if(!this.getChildren().isEmpty()){
            ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
            callback.accept(shipComponentView);
        }
    }

    public void resetOnMouseClickedItemPanes(){
        if(!this.getChildren().isEmpty()){
            ShipComponentView shipComponentView = (ShipComponentView) this.getChildren().getFirst();
            for(ItemPane itemPane : shipComponentView.getItemPanes()){
                itemPane.setOnMouseClicked(null);
            }
        }
    }



}
