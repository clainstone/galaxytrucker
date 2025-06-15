package it.polimi.ingsw.client.gui.panes.timer;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.Serializable;
import java.util.Objects;
import java.util.Stack;

public class TimerView extends StackPane implements Serializable {

    private final String imagePath = "/graphic/timer/timer1.png";
    private final Image image;
    private final ImageView imageView;

    public TimerView() {
        image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(imagePath)));
        imageView = new ImageView(image);
        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(imageView);
    }

    public Image getImage(){
        return image;
    }

    public ImageView getImageView(){
        return imageView;
    }
}
