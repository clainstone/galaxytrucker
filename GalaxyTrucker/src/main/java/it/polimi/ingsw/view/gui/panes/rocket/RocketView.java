package it.polimi.ingsw.view.gui.panes.rocket;

import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.view.gui.AppConstants;
import it.polimi.ingsw.view.gui.viewmodel.rocket.RocketViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class RocketView extends AnchorPane {

    RocketViewModel model;

    public RocketView(RocketColor rocketColor){
        model = new RocketViewModel(rocketColor);
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.setOnMouseClicked(e -> {
            imageView.setRotate(imageView.getRotate() + 90);
        });

        imageView.setFitWidth(AppConstants.ROCKET_WIDTH);
        imageView.setFitHeight(AppConstants.ROCKET_HEIGHT);

        imageView.setTranslateY(-17);
        imageView.setTranslateX(-10);

        getChildren().add(imageView);

        this.setOnDragDetected((e) -> {
            Dragboard db = this.startDragAndDrop(TransferMode.COPY);

            ClipboardContent content = new ClipboardContent();
            content.putString("Circle source text");
            db.setContent(content);
        });
    }

    public static RocketView createRocketView(RocketColor rocketColor){
        return new RocketView(rocketColor);
    }

}
