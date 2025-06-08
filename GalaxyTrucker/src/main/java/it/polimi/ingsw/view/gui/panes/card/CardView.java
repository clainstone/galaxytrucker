package it.polimi.ingsw.view.gui.panes.card;

import it.polimi.ingsw.view.gui.AppConstants;
import it.polimi.ingsw.view.gui.viewmodel.card.CardViewModel;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;


public class CardView extends Pane {

    private CardViewModel model;
    private BooleanProperty isFrontShown = new SimpleBooleanProperty(false);

    public CardView(CardViewModel model){
        this.model = model;
        Image frontImage = new Image(model.frontImagePathProperty().get());
        ImageView fronView = new ImageView(frontImage);
        fronView.setSmooth(true);
        fronView.setCache(true);
        fronView.setPreserveRatio(true);

        fronView.setFitHeight(AppConstants.CARD_HEIGHT);

        Image backImage = new Image(model.backImagePathProperty().get());
        ImageView backView = new ImageView(backImage);
        backView.setSmooth(true);
        backView.setCache(true);
        backView.fitWidthProperty().bind(fronView.fitWidthProperty());
        backView.fitHeightProperty().bind(fronView.fitHeightProperty());
        backView.preserveRatioProperty().bind(fronView.preserveRatioProperty());


        StackPane root = new StackPane();
        root.getChildren().addAll(fronView, backView);
        root.prefWidthProperty().bind(this.widthProperty());
        root.prefHeightProperty().bind(this.heightProperty());
        this.getChildren().add(root);

        isFrontShown.addListener((observable, oldValue, newValue) -> {
            if(newValue){
                backView.setVisible(false);
                fronView.setVisible(true);
            }else{
                backView.setVisible(true);
                fronView.setVisible(false);
            }
        });

        root.setOnMouseClicked((e)->{
            isFrontShown.set(!isFrontShown.get());
        });


        this.setOnDragDetected((e) -> {
            Dragboard db = this.startDragAndDrop(TransferMode.COPY);
        });
    }

}
