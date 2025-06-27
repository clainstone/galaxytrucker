package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.imageregistry.ImageRegistry;
import it.polimi.ingsw.model.Goods.Goods;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class ItemPane extends StackPane {

    private final double ITEM_SCALING = 0.5;
    private int rawIndex;
    private int columnIndex;
    private int indexOnTheCard;
    private final ImageView imageView = new ImageView();


    public ItemPane(int rawIndex, int columnIndex, int indexOnTheCard) {
        this.rawIndex = rawIndex;
        this.columnIndex = columnIndex;
        this.indexOnTheCard = indexOnTheCard;
        setImageView();
    }

    public ItemPane() {
        setImageView();
    }

    public void replacePane(ItemPaneType itemPaneType) {
        imageView.setVisible(true);
        imageView.setImage(ImageRegistry.getInstance().getImage(itemPaneType));
    }

    public void replacePane(Goods goods) {
        imageView.setVisible(true);
        imageView.setImage(ImageRegistry.getInstance().getImage(getItemPaneType(goods)));
    }


    public void clear() {
        hideAll();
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

    private void hideAll() {
        imageView.setVisible(false);
    }

    private ItemPaneType getItemPaneType(Goods goods) {
        switch (goods.getColor()) {
            case RED:
                return ItemPaneType.RED_GOOD;
            case BLUE:
                return ItemPaneType.BLUE_GOOD;
            case GREEN:
                return ItemPaneType.GREEN_GOOD;
            case YELLOW:
                return ItemPaneType.YELLOW_GOOD;
            default:
                return null;
        }
    }

    private void setImageView() {
        imageView.setSmooth(true);
        imageView.setCache(true);
        imageView.fitWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        imageView.fitHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
        this.getChildren().add(imageView);
    }

}
