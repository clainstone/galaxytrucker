package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerInfoBox extends VBox implements ViewLifeCycle {

    private final int ANIMATION_DURATION = 200;
    private final double ANIMATION_SCALING = 1.2;
    private final double FONT_SCALE_FATCTOR = 10;
    private PlayerViewModel model;
    private Label nickname;
    private Label credits;
    private ScaleTransition scaleInTextField;
    private ScaleTransition scaleOutTextField;
    private ScaleTransition scaleInCredits;
    private ScaleTransition scaleOutCredits;
    private int HEIGHT_SPACING_RATIO = 3;

/*================================CONSTRUCTORS AREA==================================*/
    public PlayerInfoBox() {

        model = GameViewModel.getInstance().getPlayerViewModel(GUIClientController.getInstance().getNickname());
        if (model != null) {
            initialize();
            setupBindings();
        } else throw new IllegalStateException("PlayerViewModel not found");
    }

    private void setupFontListeners() {

    }

    private void addFontListener(Label label, double scalingFactor) {
        this.widthProperty().addListener((observable, oldValue, newValue) -> {
            label.setFont(Font.font(label.getFont().getFamily(), FontWeight.BOLD, newValue.doubleValue() / scalingFactor));
            label.setTextFill(Color.YELLOW);
        });
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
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


        setPickOnBounds(false);
        addFontListener(nickname, FONT_SCALE_FATCTOR);
        addFontListener(credits, FONT_SCALE_FATCTOR);
        getChildren().add(nickname);
        getChildren().add(credits);

        this.spacingProperty().bind(this.heightProperty().divide(HEIGHT_SPACING_RATIO));
    }

    @Override
    public void setupBindings() {
        nickname.textProperty().bind(model.nicknameProperty());
        credits.textProperty().bind(model.creditsProperty().asString("Credits: %d"));
    }

    @Override
    public void dispose() {
        nickname.textProperty().unbind();
        credits.textProperty().unbind();
    }
}
