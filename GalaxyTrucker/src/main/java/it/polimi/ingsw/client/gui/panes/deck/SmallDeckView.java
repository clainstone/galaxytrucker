package it.polimi.ingsw.client.gui.panes.deck;

import it.polimi.ingsw.client.gui.panes.card.CardView;
import it.polimi.ingsw.client.gui.viewmodel.card.CardViewModel;
import it.polimi.ingsw.client.gui.viewmodel.deck.SmallDeckViewModel;
import javafx.scene.Node;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;

import java.util.ListIterator;


public class SmallDeckView extends StackPane {

    private final SmallDeckViewModel model;



    public SmallDeckView(SmallDeckViewModel model) {
        this.model = model;
        this.setPickOnBounds(false);
        this.setBackground(Background.EMPTY);
        ListIterator<CardViewModel> iterator = model.cardsProperty().get().listIterator(model.cardsProperty().get().size());
        while (iterator.hasPrevious()) {
            CardViewModel card = iterator.previous();
            CardView cardView = new CardView(card);
            //TODO remove this
            cardView.setShowFront(true);
            cardView.prefWidthProperty().bind(this.widthProperty());
            cardView.prefHeightProperty().bind(this.heightProperty());
            this.getChildren().add(cardView);
        }

        this.setOnMouseClicked((e) -> {
            moveTopCardBottom();
            e.consume();
        });
    }


    private void moveTopCardBottom() {

        if (!this.getChildren().isEmpty()) {

            Node topCardView = this.getChildren().getLast();

            this.getChildren().remove(topCardView);

            this.getChildren().add(0, topCardView);
            System.out.println("Spostata carta dal top al fondo.");
        } else {
            System.out.println("Il mazzo è vuoto!");
        }
    }
}