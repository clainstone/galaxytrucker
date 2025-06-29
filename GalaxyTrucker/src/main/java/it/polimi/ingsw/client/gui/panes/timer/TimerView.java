package it.polimi.ingsw.client.gui.panes.timer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.io.Serializable;
import java.util.Objects;
import java.util.Stack;

public class TimerView extends StackPane implements Serializable {

    private final String imagePath = getClass().getResource("/graphic/timer/timer1.png").toString();
    private final Image image;
    private final ImageView imageView;

    public TimerView() {
        image = new Image(imagePath);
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
