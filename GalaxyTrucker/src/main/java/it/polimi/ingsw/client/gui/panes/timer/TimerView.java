package it.polimi.ingsw.client.gui.panes.timer;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.Serializable;

public class TimerView extends StackPane implements Serializable {

    private final String imagePath = getClass().getResource("/graphic/timer/timer1.png").toString();
    private final Image image;
    private final ImageView imageView;

/*================================CONSTRUCTORS AREA==================================*/
    public TimerView() {
        image = new Image(imagePath);
        imageView = new ImageView(image);
        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());


        this.getChildren().add(imageView);
    }

/*================================GETTERS AREA==================================*/
    public Image getImage() {
        return image;
    }

    public ImageView getImageView() {
        return imageView;
    }
}
