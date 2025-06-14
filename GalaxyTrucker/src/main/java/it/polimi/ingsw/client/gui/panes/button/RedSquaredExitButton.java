package it.polimi.ingsw.client.gui.panes.button;

import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import javafx.animation.ScaleTransition;
import javafx.event.Event;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.Objects;
import java.util.function.Consumer;

public class RedSquaredExitButton extends StackPane {


    private final String IMAGE_PATH = "/graphic/buttons/exit-full-screen.png";

    private Image image;
    private ImageView imageView;
    private Consumer<Event> onClickCallback;

    private final int ANIMATION_DURATION = 100;
    private final double ANIMATION_SCALING = 1.2;

    private final double OPACITY_WHEN_PRESSED = 0.5;

    private ScaleTransition scaleIn;
    private ScaleTransition scaleOut;



    public RedSquaredExitButton(){
        image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(IMAGE_PATH)));
        imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        scaleIn = new ScaleTransition(Duration.millis(ANIMATION_DURATION), this);
        scaleOut = new ScaleTransition(Duration.millis(ANIMATION_DURATION), this);
        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());


        AnimationSetter.onEnterAnimation(this, scaleIn, scaleOut, ANIMATION_SCALING);
        AnimationSetter.onExitAnimation(this, scaleOut, scaleIn );
        AnimationSetter.onPressedAnimation(this, OPACITY_WHEN_PRESSED);
        AnimationSetter.onReleasedAnimation(this);
        setPickOnBounds(false);
        this.getChildren().add(imageView);
    }


    public void setOnClickCallback(Consumer<Event> callback){
        this.onClickCallback = callback;
        imageView.setOnMouseClicked(e -> {
            if(onClickCallback!=null){
                onClickCallback.accept(e);
            }
            else System.out.println("No callback set for red squared exit button");
        });
    }


}
