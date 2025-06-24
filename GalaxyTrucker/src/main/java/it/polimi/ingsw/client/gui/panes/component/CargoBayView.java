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
            for(Goods goods : added){
                int index = goodsList.indexOf(goods);
                ItemPane itemPane = getComponent(index);
                itemPane.addPane(GoodsView.createGoodsView(goods.getColor()));
            }
        };
        goodsList.addListener(invalidationListener);
    }

    @Override
    public void initialize() {
        goodsList = model.goodsProperty();
        for(Goods goods : goodsList){
            int index = goodsList.indexOf(goods);
            ItemPane itemPane = getComponent(index);
            itemPane.addPaneNoTransition(GoodsView.createGoodsView(goods.getColor()));
        }
    }
}
