package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.battery.BatteryView;
import it.polimi.ingsw.client.gui.panes.crew.AlienView;
import it.polimi.ingsw.client.gui.panes.crew.HumanView;
import it.polimi.ingsw.client.gui.panes.goods.GoodsView;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.HashMap;

public class ItemPane extends StackPane {

    private final double ITEM_SCALING = 0.5;
    private int rawIndex;
    private int columnIndex;
    private int indexOnTheCard;
    private HashMap<ItemPaneType, Pane> objectPoolingMap = new HashMap<>();


    public ItemPane(int rawIndex, int columnIndex, int indexOnTheCard) {
        this.rawIndex = rawIndex;
        this.columnIndex = columnIndex;
        this.indexOnTheCard = indexOnTheCard;
        populate();
    }

    public ItemPane() {
        populate();
    }

    public void replacePane(ItemPaneType itemPaneType) {
        hideAll();
        Pane pane = objectPoolingMap.get(itemPaneType);
        pane.setVisible(true);
        pane.setMouseTransparent(false);
    }

    public void replacePane(Goods goods) {
        ItemPaneType itemPaneType = getItemPaneType(goods);
        if (itemPaneType != null) replacePane(itemPaneType);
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


    private void setPaneBindings(Pane pane) {
        pane.minWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.minHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
        pane.maxWidthProperty().bind(this.widthProperty().multiply(ITEM_SCALING));
        pane.maxHeightProperty().bind(this.heightProperty().multiply(ITEM_SCALING));
    }

    private void populate() {
        objectPoolingMap.put(ItemPaneType.RED_GOOD, GoodsView.createGoodsView(GoodsColor.RED));
        objectPoolingMap.put(ItemPaneType.BLUE_GOOD, GoodsView.createGoodsView(GoodsColor.BLUE));
        objectPoolingMap.put(ItemPaneType.YELLOW_GOOD, GoodsView.createGoodsView(GoodsColor.YELLOW));
        objectPoolingMap.put(ItemPaneType.GREEN_GOOD, GoodsView.createGoodsView(GoodsColor.GREEN));
        objectPoolingMap.put(ItemPaneType.BATTERY, BatteryView.createBatteryView());
        objectPoolingMap.put(ItemPaneType.HUMAN, HumanView.createHumanView());
        objectPoolingMap.put(ItemPaneType.BROWN_ALIEN, AlienView.createAlienView(AlienColor.BROWN));
        objectPoolingMap.put(ItemPaneType.PURPLE_ALIEN, AlienView.createAlienView(AlienColor.PURPLE));
        for (Pane pane : objectPoolingMap.values()) {
            setPaneBindings(pane);
            this.getChildren().add(pane);
            pane.setVisible(false);
        }
    }

    private void hideAll() {
        for (Node node : this.getChildren()) {
            node.setVisible(false);
        }
    }

    private ItemPaneType getItemPaneType(Goods goods) {
        switch (goods.getColor()) {
            case RED: return ItemPaneType.RED_GOOD;
            case BLUE: return ItemPaneType.BLUE_GOOD;
            case GREEN: return ItemPaneType.GREEN_GOOD;
            case YELLOW: return ItemPaneType.YELLOW_GOOD;
            default: return null;
        }
    }

}
