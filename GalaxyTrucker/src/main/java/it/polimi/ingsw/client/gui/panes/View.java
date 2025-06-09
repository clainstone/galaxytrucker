package it.polimi.ingsw.client.gui.panes;

import javafx.scene.layout.Pane;

import java.util.function.Consumer;

public interface View {


    public Pane getRoot();
    public void showConfirmationDialog(String title, String message, Consumer<Boolean> onConfirm);
}
