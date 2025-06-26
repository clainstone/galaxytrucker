package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.goods.GoodsView;
import it.polimi.ingsw.client.gui.viewmodel.components.CargoBayViewModel;
import it.polimi.ingsw.model.Goods.Goods;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ListProperty;

import java.util.ArrayList;

public class CargoBayView extends ShipComponentView implements ViewLifeCycle {

    private CargoBayViewModel model;
    private ListProperty<Goods> goodsList;
    private InvalidationListener invalidationListener;

    public CargoBayView(CargoBayViewModel viewModel) {
        super(viewModel);
        model = viewModel;
        initialize();
        setupBindings();
    }

    @Override
    public void dispose() {
        super.dispose();
        goodsList.removeListener(invalidationListener);
    }

    @Override
    public void setupBindings() {
        invalidationListener = (obs) -> {
            ArrayList<Goods> added = new ArrayList<>(goodsList);
            int index = 0;
            for (ItemPane itemPane : itemPaneMap.values()) {
                itemPane.clear();
            }
            for (Goods goods : added) {
                ItemPane itemPane = getComponent(index);
                itemPane.replacePane(GoodsView.createGoodsView(goods.getColor()));
                index++;
            }
        };
        goodsList.addListener(invalidationListener);
    }

    @Override
    public void initialize() {
        goodsList = model.goodsProperty();
        int index = 0;
        for (Goods goods : goodsList) {
            ItemPane itemPane = getComponent(index);
            itemPane.replacePane(GoodsView.createGoodsView(goods.getColor()));
            index++;
        }
    }
}
