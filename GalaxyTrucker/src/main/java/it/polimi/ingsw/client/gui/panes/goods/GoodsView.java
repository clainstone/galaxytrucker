package it.polimi.ingsw.client.gui.panes.goods;

import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.viewmodel.goods.GoodsViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;

public class GoodsView extends Pane {

    private GoodsViewModel model;

    public GoodsView(GoodsColor color) {
        model = new GoodsViewModel(color);
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());

        getChildren().add(imageView);
    }

    public static GoodsView createGoodsView(GoodsColor color){
        return new GoodsView(color);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == null) return false;
        if(obj == this) return true;
        if(obj.getClass() != GoodsView.class) return false;
        GoodsView other = (GoodsView) obj;
        return this.model.equals(other.model);
    }
}
