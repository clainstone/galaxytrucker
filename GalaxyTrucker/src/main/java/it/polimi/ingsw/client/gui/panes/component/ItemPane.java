package it.polimi.ingsw.client.gui.panes.component;

import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

public class ItemPane extends StackPane {

    private final double ITEM_SCALING = 0.5;
    private int rawIndex;
    private int columnIndex;
    private int indexOnTheCard;


    public ItemPane(int rawIndex, int columnIndex, int indexOnTheCard) {
        this.rawIndex = rawIndex;
        this.columnIndex = columnIndex;
        this.indexOnTheCard = indexOnTheCard;
    }

    public ItemPane() {
    }

    public void replacePane(Pane pane) {
        if ( !this.getChildren().contains(pane)) {
            this.setMouseTransparent(true);
            setPaneBindings(pane);
            this.getChildren().setAll(pane);
            this.setMouseTransparent(false);
        }
    }

    public void clear() {
        if ( !this.getChildren().isEmpty()) {
            this.setMouseTransparent(true);
            this.getChildren().setAll();
            this.setMouseTransparent(false);
        }
    }

    public boolean isEmpty() {
        return this.getChildren().isEmpty();
    }

    public int getIndex() {
        return this.indexOnTheCard;
    }

    public void setIndex(int index) {
        this.indexOnTheCard = index;
    }


    private void setPaneBindings(Pane pane) {
        pane.minWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.minHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
        pane.maxWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.maxHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
    }

}
