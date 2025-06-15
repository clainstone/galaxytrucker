package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.panes.deck.SmallDeckView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.stagemanager.StageManager;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightBoardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;


public class GameDeckPane extends HBox implements ViewLifeCycle {

    private SmallDeckView coveredCards;
    private CardView currentCard;

    private ChangeListener<StatusCode> drawCardStatusCodeListener;
    private ChangeListener<CardViewModel> currentCardViewModelListener;


    public GameDeckPane() {

        initialize();
        setupBindings();
        this.setAlignment(Pos.CENTER);
        this.getChildren().addAll(coveredCards);

    }

    @Override
    public void initialize() {
        coveredCards = new SmallDeckView(FlightBoardViewModel.getInstance().gameObservableDeckProperty().get());
        coveredCards.minWidthProperty().bind(this.widthProperty().multiply(0.45));
        coveredCards.minHeightProperty().bind(this.heightProperty());
        coveredCards.maxWidthProperty().bind(this.widthProperty().multiply(0.45));
        coveredCards.maxHeightProperty().bind(this.heightProperty());

        if (GameContextBeanViewModel.getInstance().currentCardProperty().get() != null) {
            currentCard = new CardView(GameContextBeanViewModel.getInstance().currentCardProperty().get());
            currentCard.minWidthProperty().bind(this.widthProperty().multiply(0.45));
            currentCard.minHeightProperty().bind(this.heightProperty());
            currentCard.maxWidthProperty().bind(this.widthProperty().multiply(0.45));
            currentCard.maxHeightProperty().bind(this.heightProperty());
            currentCard.showFront();
            Platform.runLater(() -> this.getChildren().addFirst(currentCard));
        }
    }


    @Override
    public void setupBindings() {
        currentCardViewModelListener = (obs, oldVal, newVal) -> {
            Platform.runLater(() -> {
                if (newVal != null && !newVal.equals(oldVal)) {
                    if (currentCard != null) this.getChildren().remove(currentCard);
                    currentCard = new CardView(newVal);
                    currentCard.minWidthProperty().bind(this.widthProperty().multiply(0.45));
                    currentCard.minHeightProperty().bind(this.heightProperty());
                    currentCard.maxWidthProperty().bind(this.widthProperty().multiply(0.45));
                    currentCard.maxHeightProperty().bind(this.heightProperty());
                    currentCard.showFront();
                    this.getChildren().addFirst(currentCard);
                }
            });
        };
        GameContextBeanViewModel.getInstance().currentCardProperty().addListener(currentCardViewModelListener);


        coveredCards.setOnMouseClicked(() -> {
            Request request = new Request();
            drawCardStatusCodeListener = (obs, oldVal, newVal) -> {
                if (newVal.equals(StatusCode.OK)) {
                    StageManager.getInstance().showInfo("Card drawn");
                } else {
                    StageManager.getInstance().showError("Error: " + newVal.toString());
                }
                request.getStatusCodeProperty().removeListener(drawCardStatusCodeListener);
            };
            request.getStatusCodeProperty().addListener(drawCardStatusCodeListener);
            CommandGenerator.getInstance().drawCardCommand(request);
        });
        coveredCards.setOnUpdatedCallback((cardView) -> {
            //cardView.setShowFront(false);
        });
    }


    @Override
    public void dispose() {
        GameContextBeanViewModel.getInstance().currentCardProperty().removeListener(currentCardViewModelListener);
    }
}
