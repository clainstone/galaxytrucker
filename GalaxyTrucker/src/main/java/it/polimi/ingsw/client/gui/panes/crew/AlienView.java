package it.polimi.ingsw.client.gui.panes.crew;

import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.viewmodel.crew.AlienViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;

public class AlienView extends Pane {

    private AlienViewModel model;

    public AlienView(AlienColor color) {
        model = new AlienViewModel(color);
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.setOnMouseClicked(e -> {
            imageView.setRotate(imageView.getRotate() + 90);
        });

        imageView.setFitWidth(AppConstants.ALIEN_WIDTH);
        imageView.setFitHeight(AppConstants.ALIEN_HEIGHT);

        getChildren().add(imageView);

        this.setOnDragDetected((e) -> {
            Dragboard db = this.startDragAndDrop(TransferMode.COPY);

            ClipboardContent content = new ClipboardContent();
            content.putString("Circle source text");
            db.setContent(content);
        });

    }

    public static AlienView createAlienView(AlienColor color) {
        return new AlienView(color);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == null) return false;
        if(obj == this) return true;
        if(obj.getClass() != AlienView.class) return false;
        AlienView other = (AlienView) obj;
        return this.model.equals(other.model);
    }

}
