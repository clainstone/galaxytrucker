package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.Transition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.function.Consumer;

public interface DynamicPane  {

    public void showError(String text);
    public void showInfo(String text);
    public void showConfirmationDialog(Consumer<Boolean> callback,String title,String... choices);
    public TranslateTransition translate(Direction direction, boolean wasCurrentPane);


}
