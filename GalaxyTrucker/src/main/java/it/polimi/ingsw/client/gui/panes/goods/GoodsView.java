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
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.setOnMouseClicked(e -> {
            imageView.setRotate(imageView.getRotate() + 90);
        });

        imageView.setFitWidth(AppConstants.GOODS_WIDTH);
        imageView.setFitHeight(AppConstants.GOODS_HEIGTH);

        getChildren().add(imageView);

        this.setOnDragDetected((e) -> {
            Dragboard db = this.startDragAndDrop(TransferMode.COPY);

            ClipboardContent content = new ClipboardContent();
            content.putString("Circle source text");
            db.setContent(content);
        });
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
