package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.w3c.dom.Text;

public class PlayerInfoBox extends VBox implements ViewLifeCycle {

     private PlayerViewModel model;

     private Label nickname;
     private Label credits;

     private ScaleTransition scaleInTextField;
     private ScaleTransition scaleOutTextField;

     private ScaleTransition scaleInCredits;
     private ScaleTransition scaleOutCredits;

     private final int ANIMATION_DURATION = 200;
     private final double ANIMATION_SCALING = 1.2;

     private final double FONT_SCALE_FATCTOR = 10;

     private int HEIGHT_SPACING_RATINO =3;

    public PlayerInfoBox() {

        model = GameViewModel.getInstance().getPlayerViewModel(GUIClientController.getInstance().getNickname());
        if(model!=null){
            initialize();
            setupBindings();
        }
        else throw new IllegalStateException("PlayerViewModel not found");
    }

    @Override
    public void initialize() {
        nickname = new Label();
        nickname.setAlignment(Pos.TOP_LEFT);

        nickname.minHeightProperty().bind(this.heightProperty());
        nickname.maxHeightProperty().bind(this.heightProperty());
        nickname.minWidthProperty().bind(this.widthProperty());
        nickname.maxWidthProperty().bind(this.widthProperty());

        credits = new Label();
        credits.setAlignment(Pos.TOP_LEFT);
        credits.minHeightProperty().bind(this.heightProperty());
        credits.maxHeightProperty().bind(this.heightProperty());
        credits.minWidthProperty().bind(this.widthProperty());
        credits.maxWidthProperty().bind(this.widthProperty());
        setupFontListeners();

        setupAnimations();

        setPickOnBounds(false);
        addFontListener(nickname,FONT_SCALE_FATCTOR);
        addFontListener(credits,FONT_SCALE_FATCTOR);
        getChildren().add(nickname);
        getChildren().add(credits);

        this.spacingProperty().bind(this.heightProperty().divide(HEIGHT_SPACING_RATINO));
    }

    @Override
    public void setupBindings(){
        nickname.textProperty().bind(model.nicknameProperty());
        credits.textProperty().bind(model.creditsProperty().asString("Credits: %d"));
    }



    private void setupAnimations(){
       scaleInTextField = new ScaleTransition(Duration.millis(ANIMATION_DURATION), nickname);
       scaleOutTextField = new ScaleTransition(Duration.millis(ANIMATION_DURATION), nickname);
       scaleInCredits = new ScaleTransition(Duration.millis(ANIMATION_DURATION), credits);
       scaleOutCredits = new ScaleTransition(Duration.millis(ANIMATION_DURATION), credits);

        AnimationSetter.onEnterAnimation(nickname,scaleInTextField,scaleOutTextField,ANIMATION_SCALING);
        AnimationSetter.onExitAnimation(nickname,scaleOutTextField,scaleInTextField);
        AnimationSetter.onEnterAnimation(credits,scaleInCredits,scaleOutCredits,ANIMATION_SCALING);
        AnimationSetter.onExitAnimation(credits,scaleOutCredits,scaleInCredits);
    }

    private void setupFontListeners(){

    }

    private void addFontListener(Label label, double scalingFactor){
        this.widthProperty().addListener((observable, oldValue, newValue) -> {
            label.setFont(Font.font(label.getFont().getFamily(), FontWeight.BOLD, newValue.doubleValue()/scalingFactor));
            label.setTextFill(Color.YELLOW);
        });
    }

    @Override
    public void dispose() {
        nickname.textProperty().unbind();
        credits.textProperty().unbind();
    }
}
