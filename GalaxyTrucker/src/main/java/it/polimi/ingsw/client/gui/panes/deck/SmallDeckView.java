package it.polimi.ingsw.client.gui.panes.deck;

import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Consumer;


public class SmallDeckView extends StackPane {

    private final SmallDeckViewModel model;
    private final ObservableList<CardViewModel> cards;
    private final HashMap<CardViewModel, CardView> viewModelViewMap = new HashMap<>();
    private Runnable onClickDetectedCallback;
    private Consumer<CardView> onUpdatedCallback;

    public SmallDeckView(SmallDeckViewModel model) {
        this.model = model;
        this.setPickOnBounds(false);
        cards = model.cardsProperty().get();
        ListIterator<CardViewModel> iterator = model.cardsProperty().get().listIterator(model.cardsProperty().get().size());
        while (iterator.hasPrevious()) {
            CardViewModel card = iterator.previous();
            CardView cardView = new CardView(card);
            viewModelViewMap.put(card, cardView);
            this.getChildren().add(cardView);
        }
        setupBindings();
    }


    private void setupBindings() {
        this.setOnMouseClicked(e -> {
            if (onClickDetectedCallback != null) {
                System.out.println("Card clicked");
                onClickDetectedCallback.run();
            } else System.out.println("No callback set for card");
        });


        model.cardsProperty().addListener((ListChangeListener<CardViewModel>) c -> {
            while (c.next()) {
                Platform.runLater(() -> {
                    if (c.wasRemoved()) {
                        List<CardViewModel> removedCards = new ArrayList<>(c.getRemoved());
                        removedCards.forEach((r -> {
                            CardView viewToRemove = viewModelViewMap.get(r);
                            if (viewToRemove != null) {
                                FadeTransition fadeOut = new FadeTransition(Duration.millis(300), viewToRemove);
                                fadeOut.setFromValue(1.0);
                                fadeOut.setToValue(0.0);
                                fadeOut.setOnFinished(event -> {
                                    this.getChildren().remove(viewToRemove);
                                    viewModelViewMap.remove(r);
                                });
                                fadeOut.play();
                            }
                        }));
                    }
                    if (c.wasAdded()) {
                        List<CardViewModel> addedCards = new ArrayList<>(c.getAddedSubList());
                        addedCards.forEach((r -> {
                            CardView cardView = new CardView(r);
                            viewModelViewMap.put(r, cardView);
                            this.getChildren().add(cardView);
                            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), cardView);
                            fadeIn.setFromValue(0.0);
                            fadeIn.setToValue(1.0);
                            fadeIn.play();
                        }));
                    }


                    if (onUpdatedCallback != null) {
                        if (!model.cardsProperty().get().isEmpty()) {
                            CardViewModel firstCard = model.cardsProperty().get().getFirst();
                            CardView firstCardView = viewModelViewMap.get(firstCard);
                            if (firstCardView != null) {
                                Platform.runLater(() -> {
                                    onUpdatedCallback.accept(firstCardView);
                                });
                            }
                        }

                    }
                });
            }
            ;
        });
    }

    public void setOnMouseClicked(Runnable callback) {
        this.onClickDetectedCallback = callback;
    }

    public void setOnUpdatedCallback(Consumer<CardView> callback) {
        this.onUpdatedCallback = callback;
    }
}
