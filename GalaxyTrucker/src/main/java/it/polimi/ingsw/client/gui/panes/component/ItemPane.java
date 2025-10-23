package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.imageregistry.ImageRegistry;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.RocketColor;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class ItemPane extends StackPane {

    private final double ITEM_SCALING = 0.5;
    private final ImageView imageView = new ImageView();
    private int rawIndex;
    private int columnIndex;
    private int index;


/*================================CONSTRUCTORS AREA==================================*/
    public ItemPane(int rawIndex, int columnIndex, int index) {
        this.rawIndex = rawIndex;
        this.columnIndex = columnIndex;
        this.index = index;
        setImageView();
    }

    public ItemPane() {
        setImageView();
    }

    public ItemPane(int index) {
        this.index = index;
        setImageView();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void replacePane(ItemPaneType itemPaneType) {
        imageView.setVisible(true);
        imageView.setImage(ImageRegistry.getInstance().getImage(itemPaneType));
    }

    public void replacePane(Goods goods) {
        imageView.setVisible(true);
        imageView.setImage(ImageRegistry.getInstance().getImage(getItemPaneType(goods)));
    }

    public void replacePane(RocketColor rocketColor) {
        imageView.setVisible(true);
        imageView.setImage(ImageRegistry.getInstance().getImage(getItemPaneType(rocketColor)));
    }

    public void clear() {
        hideAll();
    }

/*================================GETTERS AREA==================================*/
    public boolean isEmpty() {
        return this.getChildren().isEmpty();
    }

    public int getIndex() {
        return this.index;
    }

//*================================SETTERS AREA==================================*/
    public void setImageViewDimension(double scaling) {
        imageView.fitWidthProperty().bind(this.widthProperty().multiply(scaling));
        imageView.fitHeightProperty().bind(this.heightProperty().multiply(scaling));
    }

    public void setIndex(int index) {
        this.index = index;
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

    private ItemPaneType getItemPaneType(RocketColor rocketColor) {
        switch (rocketColor) {
            case RED:
                return ItemPaneType.RED_ROCKET;
            case BLUE:
                return ItemPaneType.BLUE_ROCKET;
            case GREEN:
                return ItemPaneType.GREEN_ROCKET;
            case YELLOW:
                return ItemPaneType.YELLOW_ROCKET;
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
