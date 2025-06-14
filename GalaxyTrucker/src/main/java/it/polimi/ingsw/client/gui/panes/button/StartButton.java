package it.polimi.ingsw.client.gui.panes.button;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.Event;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.Objects;
import java.util.function.Consumer;

public class StartButton extends StackPane{

    private final String IMAGE_PATH = "/graphic/buttons/start-button.png";
    private final Image image;
    private final ImageView imageView;

    private final int ANIMATION_DURATION = 500;
    private final double ANIMATION_SCALING = 0.2;

    private final double OPACITY_WHEN_PRESSED = 0.7;

    private final ScaleTransition scaleTransition;
    private FadeTransition fadeTransition;
    private ChangeListener<PlayerStateName> stateListener;
    private Consumer<Event> onClickCallback;
    private ChangeListener<Boolean> someoneSaidStartListener;



    private BooleanProperty someoneSaidStartProperty;


    private BooleanProperty toBeRemoved = new SimpleBooleanProperty(false);

    public StartButton() {
        image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(IMAGE_PATH)));
        imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());

        scaleTransition = new ScaleTransition(Duration.millis(ANIMATION_DURATION), this);
        scaleTransition.setByX(ANIMATION_SCALING);
        scaleTransition.setByY(ANIMATION_SCALING);
        scaleTransition.setCycleCount(Animation.INDEFINITE);
        scaleTransition.setAutoReverse(true);

        this.setOpacity(0);
        this.setVisible(false);
        this.setMouseTransparent(true);

        AnimationSetter.onPressedAnimation(this, OPACITY_WHEN_PRESSED);
        AnimationSetter.onReleasedAnimation(this);

        addListener();
        createBindings();
        this.getChildren().add(imageView);
    }


    private void addListener() {
        stateListener = (observable, oldValue, newValue) -> {
            if(newValue!=null) {
                if (newValue == PlayerStateName.START) {
                    show();
                    GUIClientController.getInstance().getCurrentState().removeListener(stateListener);
                }
            }
        };
        GUIClientController.getInstance().getCurrentState().addListener(stateListener);
    }

    ;

    private void addOnClickCallback() {
        this.setOnMouseClicked((e) -> {
            Request request = new Request();
            CommandGenerator.getInstance().startGameCommand(request);
        });
    }


    public BooleanProperty toBeRemovedProperty() {
        return toBeRemoved;
    }

    private void show() {
        Platform.runLater(() -> {
            fadeTransition = new FadeTransition(Duration.millis(ANIMATION_DURATION), this);
            this.setVisible(true);
            fadeTransition.setFromValue(0);
            fadeTransition.setToValue(1);
            fadeTransition.setOnFinished((e) -> {
                this.setMouseTransparent(false);
                scaleTransition.play();
                addOnClickCallback();
            });
            fadeTransition.play();
        });
    }

    private void createBindings(){
        someoneSaidStartListener = (obs, oldVal, newVal) -> {
            if(newVal){
                GameContextBeanViewModel.getInstance().someoneSaidStartProperty().removeListener(someoneSaidStartListener);
                this.setMouseTransparent(true);
                toBeRemoved.set(true);
            }
        };
        GameContextBeanViewModel.getInstance().someoneSaidStartProperty().addListener(someoneSaidStartListener);
    }

    public ScaleTransition getScaleTransition(){
        return scaleTransition;
    }

}
