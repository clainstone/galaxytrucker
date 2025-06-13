package it.polimi.ingsw.client.gui.panes.deck;

import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.function.Consumer;


public class SmallDeckView extends StackPane {

    private final SmallDeckViewModel model;
    private final ObservableList<CardViewModel> cards;
    private final HashMap<CardViewModel, CardView> viewModelViewMap = new HashMap<>();
    private CardView top;
    private Runnable onClickDetectedCallback;
    private Consumer<CardView> onUpdatedCallback;

    private ScaleTransition scaleIn;
    private ScaleTransition scaleOut;

    public SmallDeckView(SmallDeckViewModel model) {
        this.model = model;
        this.setPickOnBounds(false);
        cards = model.cardsProperty().get();
        if (cards.getFirst() != null) {
            top = new CardView(cards.getFirst());
            this.getChildren().add(top);
            viewModelViewMap.put(cards.getFirst(), top);
        }
        setupBindings();
        setUpAnimation();

    }


    private void setupBindings() {
        this.setOnMouseClicked(e -> {
            if (onClickDetectedCallback != null) {
                System.out.println("Card clicked");
                onClickDetectedCallback.run();
            } else System.out.println("No callback set for card");
        });


        model.cardsProperty().addListener((ListChangeListener<CardViewModel>) c -> {
            while (c.next()) {}
            Platform.runLater(() -> {
                if (top != null) {
                    if (model.cardsProperty().get().isEmpty()) {
                        FadeTransition ft = new FadeTransition(Duration.millis(1000), top);
                        ft.setFromValue(1);
                        ft.setToValue(0);
                        ParallelTransition parallelTransition = new ParallelTransition(ft);
                        parallelTransition.play();
                        parallelTransition.setOnFinished(event -> {
                            this.getChildren().remove(top);
                            top = null;
                        });

                    } else {
                        CardViewModel newTop = model.cardsProperty().get().getFirst();
                        CardView newTopView = new CardView(newTop);
                        if (!newTopView.equals(top)) {
                            newTopView.setOpacity(0);
                            this.getChildren().add(newTopView);
                            FadeTransition ft = new FadeTransition(Duration.millis(1000), newTopView);
                            ft.setFromValue(0);
                            ft.setToValue(1);

                            FadeTransition ft2 = new FadeTransition(Duration.millis(1000), top);
                            ft2.setFromValue(1);
                            ft2.setToValue(0);

                            ParallelTransition parallelTransition = new ParallelTransition(ft, ft2);
                            parallelTransition.play();

                            parallelTransition.setOnFinished(event -> {
                                this.getChildren().remove(top);
                                top = newTopView;
                                if (onUpdatedCallback != null) onUpdatedCallback.accept(top);
                            });
                        }

                    }
                }
            });

        });
    }


    private void setUpAnimation(){
        this.setOnMouseEntered((e) -> {
            scaleIn = new ScaleTransition(new Duration(100), this);
            scaleIn.setToX(1.2);
            scaleIn.setToY(1.2);
            if (scaleOut != null) scaleOut.stop();
            scaleIn.play();
        });

        this.setOnMouseExited((e) -> {
            scaleOut = new ScaleTransition(new Duration(100), this);
            scaleOut.setToX(1);
            scaleOut.setToY(1);
            if (scaleIn != null) scaleIn.stop();
            scaleOut.play();
        });
    }

    public void setOnMouseClicked(Runnable callback) {
        this.onClickDetectedCallback = callback;
    }

    public void setOnUpdatedCallback(Consumer<CardView> callback) {
        this.onUpdatedCallback = callback;
    }
}
