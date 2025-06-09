package it.polimi.ingsw.client.gui.panes.card;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;


public class CardView extends StackPane {

    private final CardViewModel model;
    private final BooleanProperty isFrontShown = new SimpleBooleanProperty(false);
    private final ImageView frontView;
    private final ImageView backView;

    public CardView(CardViewModel model) {
        this.model = model;


        Image frontImage = new Image(model.frontImagePathProperty().get(), true);
        frontView = new ImageView(frontImage);
        frontView.setSmooth(true);
        frontView.setCache(true);
        frontView.setPreserveRatio(true);
        frontView.setFitHeight(AppConstants.CARD_HEIGHT);


        Image backImage = new Image(model.backImagePathProperty().get(), true);
        backView = new ImageView(backImage);
        backView.setSmooth(true);
        backView.setCache(true);


        backView.fitHeightProperty().bind(frontView.fitHeightProperty());
        backView.preserveRatioProperty().bind(frontView.preserveRatioProperty());

        this.prefWidthProperty().bind(backView.fitWidthProperty());
        this.prefHeightProperty().bind(backView.fitHeightProperty());


        Rectangle frontClip = new Rectangle();
        frontClip.widthProperty().bind(this.widthProperty());
        frontClip.heightProperty().bind(this.heightProperty());
        frontClip.setArcWidth(15.0);
        frontClip.setArcHeight(15.0);
        frontView.setClip(frontClip);


        Rectangle backClip = new Rectangle();
        backClip.widthProperty().bind(this.widthProperty());
        backClip.heightProperty().bind(this.heightProperty());
        backClip.setArcWidth(15.0);
        backClip.setArcHeight(15.0);
        backView.setClip(backClip);


        this.getChildren().addAll(frontView, backView);


        setShowFront(false);

        isFrontShown.addListener((observable, oldValue, newValue) -> {
            frontView.setVisible(newValue);
            backView.setVisible(!newValue);
        });
    }

    public void turnCard() {
        isFrontShown.set(!isFrontShown.get());
    }

    public void setShowFront(boolean showFront) {
        isFrontShown.set(showFront);
    }
}