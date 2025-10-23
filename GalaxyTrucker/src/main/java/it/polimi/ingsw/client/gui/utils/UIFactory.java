package it.polimi.ingsw.client.gui.utils;

import it.polimi.ingsw.client.CommandName;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class UIFactory {

    private static final double BUTTON_WIDTH_DEF = 150;
    private static final double BUTTON_HEIGHT_DEF = 40;

/*================================CONSTRUCTORS AREA==================================*/
    private UIFactory() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static ToggleButton createToggleButton(String text, CommandName command, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setUserData(command);
        button.setToggleGroup(group);
        button.setPrefWidth(BUTTON_WIDTH_DEF);
        button.setPrefHeight(BUTTON_HEIGHT_DEF);

        //Avoids toggle button unselection
        button.onActionProperty().setValue(event -> {
            button.setSelected(true);
        });
        return button;
    }

    public static Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(BUTTON_WIDTH_DEF);
        button.setPrefHeight(BUTTON_HEIGHT_DEF);
        return button;
    }


    public static VBox createVBox(Pane pane, int spacing, int padding, double scalingFactor) {
        VBox vbox = new VBox(spacing);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(padding));
        vbox.prefWidthProperty().bind(pane.widthProperty().multiply(scalingFactor));
        vbox.prefHeightProperty().bind(pane.heightProperty().multiply(scalingFactor));
        vbox.setVisible(false);
        return vbox;
    }


}
