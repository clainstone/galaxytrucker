package it.polimi.ingsw.client.gui.panes.crew;

import it.polimi.ingsw.client.gui.viewmodel.crew.AlienViewModel;
import it.polimi.ingsw.model.Crew.AlienColor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;

public class

AlienView extends Pane {

    private AlienViewModel model;

/*================================CONSTRUCTORS AREA==================================*/
    public AlienView(AlienColor color) {
        model = new AlienViewModel(color);
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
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

/*================================PUBBLIC METHODS AREA==================================*/
    public static AlienView createAlienView(AlienColor color) {
        return new AlienView(color);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj.getClass() != AlienView.class) return false;
        AlienView other = (AlienView) obj;
        return this.model.equals(other.model);
    }

}
