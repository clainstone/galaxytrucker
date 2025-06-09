package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.panes.View;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public class ShipView implements View {

    private final StackPane root = new StackPane();

    public ShipView() {
       ShipPane shipPane = new ShipPane();
       ShipGridPane shipGridPane = new ShipGridPane();
       root.getChildren().addAll(shipPane, shipGridPane);
    }

    @Override
    public Pane getRoot() {
        return root;
    }

    @Override
    public void showConfirmationDialog(String title, String message, Consumer<Boolean> onConfirm) {

    }
}
