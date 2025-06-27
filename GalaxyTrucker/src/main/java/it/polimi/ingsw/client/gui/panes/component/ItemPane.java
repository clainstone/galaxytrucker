package it.polimi.ingsw.client.gui.panes.component;

import javafx.scene.Node;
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
        if (!this.getChildren().contains(pane)) {
            for (Node node : this.getChildren()) {
                node.setMouseTransparent(true);
                node.setVisible(false);
            }
            setPaneBindings(pane);
            this.getChildren().setAll(pane);
        }
    }

    public void clear() {
        this.getChildren().clear();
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
