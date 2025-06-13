package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.Event;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;


public class SmallDeckDialogPane extends HBox {

    private final SmallDeckViewModel model;
    private int deckNumber;
    private BooleanProperty dialogCloseProperty;
    private Dialog<String> dialog;

    private ChangeListener<StatusCode> leaveDeckStatusCodeListener;


    SmallDeckDialogPane(SmallDeckViewModel smallDeckViewModel, int deckNumber) {
        if (deckNumber < 0 || deckNumber > 3) throw new IllegalArgumentException("Deck number must be between 0 and 3");
        this.model = smallDeckViewModel;
        this.dialogCloseProperty = new SimpleBooleanProperty(false);
        this.deckNumber = deckNumber;
        this.setSpacing(20);
        this.setPickOnBounds(false);
        this.setAlignment(Pos.CENTER);
        this.setVisible(true);
        setupBindings();

    }


    private void setupBindings() {
        for (CardViewModel cardViewModel : model.cardsProperty().get()) {
            CardView cardView = new CardView(cardViewModel);
            cardView.setOnMouseClicked(e -> {
                cardView.showOtherSide();
            });
            this.getChildren().add(cardView);
        }
    }

    public void showDialog() {
        Stage primaryStage = StageManager.getInstance().getPrimaryStage();
        Platform.runLater(() -> {
            dialog = new Dialog<>();
            dialog.setTitle("Small deck cards");
            dialog.setHeaderText("Carte small deck");
            dialog.setGraphic(null);
            dialog.initOwner(primaryStage);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.getDialogPane().setContent(this);

            ButtonType closeButtonType = new ButtonType("OK");
            dialog.getDialogPane().getButtonTypes().add(closeButtonType);

            dialog.getDialogPane().maxWidthProperty().bind(primaryStage.widthProperty().multiply(0.8));
            dialog.getDialogPane().maxHeightProperty().bind(primaryStage.heightProperty().multiply(0.8));
            dialog.getDialogPane().minWidthProperty().bind(primaryStage.widthProperty().multiply(0.8));
            dialog.getDialogPane().minHeightProperty().bind(primaryStage.heightProperty().multiply(0.8));

            Button okButton = (Button) dialog.getDialogPane().lookupButton(closeButtonType);
            dialog.setOnCloseRequest(this::closeCallback);
            dialog.showAndWait();
        });
    }


    private void closeCallback(Event event) {
        event.consume();
        sendDiscardDeckCommand();
    }


    private void sendDiscardDeckCommand() {
        Request request = new Request();
        leaveDeckStatusCodeListener = ((obs, oldVal, newVal) -> {
            if (newVal == StatusCode.OK) {
                request.getStatusCodeProperty().removeListener(leaveDeckStatusCodeListener);
                deckCorrectlyDiscardedCallback();
            } else {
                StageManager.getInstance().showError("Error: " + newVal.toString());
            }
        });
        request.getStatusCodeProperty().addListener(leaveDeckStatusCodeListener);
        CommandGenerator.getInstance().discardPileInHandCommand(request);
    }

    private void deckCorrectlyDiscardedCallback() {
        Platform.runLater(() -> {
            dialog.setOnCloseRequest(((dialogEvent) -> {}));
            dialog.close();
            dialogCloseProperty.setValue(true);
        });

    }

    public BooleanProperty getDialogCloseProperty() {
        return dialogCloseProperty;
    }
}
