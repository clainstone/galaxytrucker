package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.goods.GoodsView;
import it.polimi.ingsw.client.gui.viewmodel.components.CargoBayViewModel;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ListProperty;
import javafx.collections.ListChangeListener;

import java.util.ArrayList;

public class CargoBayView extends ShipComponentView implements ViewLifeCycle {

    private CargoBayViewModel model;
    private ListProperty<Goods> goodsList;
    private InvalidationListener invalidationListener;
    private ListChangeListener<Goods> goodsListChangeListener;

    public CargoBayView(CargoBayViewModel viewModel) {
        super(viewModel);
        model = viewModel;
        initialize();
        setupBindings();
    }

    @Override
    public void dispose() {
        super.dispose();
        goodsList.removeListener(goodsListChangeListener);
    }

    @Override
    public void setupBindings() {
        goodsListChangeListener = (c) -> {
            while (c.next()) {
                //ignored
            }
            Platform.runLater(() -> {
                ArrayList<Goods> added = new ArrayList<>(goodsList);
                this.setMouseTransparent(true);
                for (int i = 0; i < itemPaneMap.size(); i++) {
                    ItemPane itemPane = getComponent(i);
                    if (i < added.size()) {
                        Goods goods = added.get(i);
                        itemPane.replacePane(goods);
                    } else {
                        itemPane.clear();
                    }
                }
                this.setMouseTransparent(false);
            });
        };
        goodsList.addListener(goodsListChangeListener);
    }



    @Override
    public void initialize() {
        goodsList = model.goodsProperty();
        int index = 0;
        for (Goods goods : goodsList) {
            ItemPane itemPane = getComponent(index);
            itemPane.replacePane(goods);
            index++;
        }
    }
}
