package it.polimi.ingsw.client.gui.panes.card;

import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.Event;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

import java.util.function.Consumer;


public class CardView extends Pane {

    private final CardViewModel model;
    private final BooleanProperty isFrontShown = new SimpleBooleanProperty(false);
    private final ImageView frontView;
    private final ImageView backView;

    private Consumer<Event> onClickCallback;

/*================================CONSTRUCTORS AREA==================================*/
    public CardView(CardViewModel model) {
        this.model = model;


        Image frontImage = new Image(model.frontImagePathProperty().get());
        frontView = new ImageView(frontImage);

        Image backImage = new Image(model.backImagePathProperty().get());
        backView = new ImageView(backImage);
        backView.fitHeightProperty().bind(frontView.fitHeightProperty());
        backView.fitWidthProperty().bind(frontView.fitWidthProperty());
        frontView.fitWidthProperty().bind(this.widthProperty());
        frontView.fitHeightProperty().bind(this.heightProperty());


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

        this.setOnMouseClicked(e -> {
            if (onClickCallback != null) {
                onClickCallback.accept(e);
            }
        });

        this.getChildren().addAll(frontView, backView);

        isFrontShown.addListener((observable, oldValue, newValue) -> {
            frontView.setVisible(newValue);
            backView.setVisible(!newValue);
        });
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void showOtherSide() {
        isFrontShown.set(!isFrontShown.get());
    }

    public void showFront() {
        isFrontShown.set(true);
    }

    public static CardView createCardView(String id) {
        CardView cardView = new CardView(FlightBoardViewModel.getInstance().getViewModel(id));
        cardView.showFront();
        return cardView;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj.getClass() != CardView.class) return false;
        CardView other = (CardView) obj;
        return this.model.equals(other.model);
    }

}