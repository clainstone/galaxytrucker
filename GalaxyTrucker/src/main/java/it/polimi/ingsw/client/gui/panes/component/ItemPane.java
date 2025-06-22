package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public class ItemPane extends StackPane {

    private final double ITEM_SCALING = 0.5;
    private final int TRANSITION_DURATION = 400;
    private int rawIndex;
    private int columnIndex;
    private int indexOnTheCard;
    private boolean dragAndDropActive;
    private Consumer<MouseEvent> onDragDetected;
    private Consumer<DragEvent> onDragOver;
    private Consumer<DragEvent> onDragDropped;
    private Consumer<DragEvent> onDragDone;

    public ItemPane(int rawIndex, int columnIndex, int indexOnTheCard) {
        this.rawIndex = rawIndex;
        this.columnIndex = columnIndex;
        this.indexOnTheCard = indexOnTheCard;
        dragAndDropActive = false;

        this.setOnDragDetected((e)->{
            if(onDragDetected != null && dragAndDropActive) onDragDetected.accept(e);
        });

        this.setOnDragOver((e)->{
            if(onDragOver != null && dragAndDropActive) onDragOver.accept(e);
        });

        this.setOnDragDropped((e)->{
            if(onDragDropped != null && dragAndDropActive) onDragDropped.accept(e);
        });

        this.setOnDragDone((e)->{
            if(onDragDone != null && dragAndDropActive) onDragDone.accept(e);
        });
    }

    public int getRawIndex() {
        return rawIndex;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public int getIndexOnTheCard() {
        return indexOnTheCard;
    }

    public void addPane(Pane pane) {
        FadeTransition fadeOut;
        ParallelTransition parallelTransition;

        this.setMouseTransparent(true);
        this.setPickOnBounds(false);

        setPaneBindings(pane);

        pane.setOpacity(0);
        this.getChildren().add(pane);
        Pane lastPane = (Pane) this.getChildren().getFirst();

        FadeTransition fadeIn = AnimationSetter.getFadeInTransition(pane, TRANSITION_DURATION);
        if (lastPane != null) fadeOut = AnimationSetter.getFadeOutTransition(lastPane, TRANSITION_DURATION);
        else fadeOut = null;

        if (lastPane != null) parallelTransition = new ParallelTransition(fadeIn, fadeOut);
        else parallelTransition = new ParallelTransition(fadeIn);

        parallelTransition.setOnFinished(event -> {
            if (lastPane != null) {
                lastPane.setVisible(false);
                this.getChildren().remove(lastPane);
            }
            this.setMouseTransparent(false);
            this.setPickOnBounds(true);
        });
        parallelTransition.play();
    }

    public void addPaneNoTransition(Pane pane){
        setPaneBindings(pane);
        this.getChildren().add(pane);
    }

    public void removePane() {
        this.getChildren().clear();
    }

    public boolean isEmpty() {
        return this.getChildren().isEmpty();
    }

    public boolean isDragAndDropActive() {
        return dragAndDropActive;
    }

    public void setDragAndDropActive(boolean dragAndDropActive) {
        this.dragAndDropActive = dragAndDropActive;
    }

    private void setPaneBindings(Pane pane){
        pane.minWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.minHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
        pane.maxWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.maxHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
    }

}
