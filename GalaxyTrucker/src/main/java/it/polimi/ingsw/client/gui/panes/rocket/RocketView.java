package it.polimi.ingsw.client.gui.panes.rocket;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import javafx.animation.ScaleTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.util.Locale;
import java.util.function.Consumer;

public class RocketView extends AnchorPane {

    private final double ANIMATION_SCALING = 1.2;
    private final double ANIMATION_DURATION = 100;
    private RocketViewModel model;
    private Consumer<MouseEvent> onClickDetectedCallback;
    private ScaleTransition scaleIn;
    private ScaleTransition scaleOut;

/*================================CONSTRUCTORS AREA==================================*/
    public RocketView(RocketViewModel model) {
        this.model = model;
        this.setPickOnBounds(false);
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.setOnMouseClicked(e -> {
            if (onClickDetectedCallback != null) {
                System.out.println("Rocket clicked");
                onClickDetectedCallback.accept(e);
            } else System.out.println("No callback set for rocket");
        });

        imageView.setFitWidth(AppConstants.ROCKET_WIDTH);
        imageView.setFitHeight(AppConstants.ROCKET_HEIGHT);

        imageView.setTranslateY(-17);
        imageView.setTranslateX(-10);
        getChildren().add(imageView);

        scaleIn = new ScaleTransition(new Duration(ANIMATION_DURATION), this);
        scaleOut = new ScaleTransition(new Duration(ANIMATION_DURATION), this);

        AnimationSetter.onEnterAnimation(this, scaleIn, scaleOut, ANIMATION_SCALING);
        AnimationSetter.onExitAnimation(this, scaleOut, scaleIn);
    }

/*================================GETTERS AREA==================================*/
    public String getRocketColorString() {
        return model.getRocketColor().toString().toLowerCase(Locale.US);
    }

//*================================SETTERS AREA==================================*/
    public void setOnClickDetectedCallback(Consumer<MouseEvent> callback) {
        this.onClickDetectedCallback = callback;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj.getClass() != RocketView.class) return false;
        RocketView other = (RocketView) obj;
        return this.model.equals(other.model);
    }

}
