package it.polimi.ingsw.client.gui.panes.crew;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.viewmodel.crew.HumanViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;

public class HumanView extends Pane {

    private HumanViewModel model;


    public HumanView() {
        model = new HumanViewModel();
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());

        imageView.setOnMouseClicked(e -> {
            imageView.setRotate(imageView.getRotate() + 90);
        });
        getChildren().add(imageView);

        this.setOnDragDetected((e) -> {
            Dragboard db = this.startDragAndDrop(TransferMode.COPY);

            ClipboardContent content = new ClipboardContent();
            content.putString("Circle source text");
            db.setContent(content);
        });
    }

    public static HumanView createHumanView() {
        return new HumanView();
    }

    @Override
    public boolean equals(Object obj){
        if(obj == null) return false;
        if(obj == this) return true;
        if(obj.getClass() != HumanView.class) return false;
        HumanView other = (HumanView) obj;
        return this.model.equals(other.model);
    }

}
