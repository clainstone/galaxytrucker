package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.request.Request;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.HashMap;

public class ButtonPane extends VBox {

    private final double ANIMATION_DURATION = 500;
    private final double SPACING_RATIO = 10;
    private HashMap<ButtonType, Button> buttons = new HashMap<>();


    public ButtonPane() {
        this.setAlignment(Pos.CENTER);
        this.spacingProperty().bind(this.heightProperty().divide(SPACING_RATIO));
    }

    public void addStopButton(){
        addButton(ButtonType.STOP, event -> { CommandGenerator.getInstance().stopCommand(new Request()); });
    }

    public void addCheckShipButton(){
        addButton(ButtonType.CHECK_SHIP,  event -> { CommandGenerator.getInstance().checkShipCommand(new Request()); });
    }

    private void addButton(ButtonType buttonType, EventHandler<ActionEvent> eventHandler){
        if(!this.getChildren().contains(buttons.get(buttonType))) {
            Button button = new Button(buttonType.getLabel());
            button.minWidthProperty().bind(this.widthProperty().divide(2));
            button.maxWidthProperty().bind(this.widthProperty().divide(2));
            button.setMouseTransparent(true);
            button.setOnAction(eventHandler);

            FadeTransition fadeIn = AnimationSetter.getFadeInTransition(button, ANIMATION_DURATION);
            fadeIn.setOnFinished(e -> {
                button.setMouseTransparent(false);
            });
            button.setVisible(true);
            buttons.put(buttonType, button);
            this.getChildren().add(button);
            fadeIn.play();
        }
    }

    public void removeAllButtons(){
        for(Button button : buttons.values()){
            if(this.getChildren().contains(button)) {
                FadeTransition fadeOut = AnimationSetter.getFadeOutTransition(button, ANIMATION_DURATION);
                fadeOut.setOnFinished(e -> {
                    button.setVisible(false);
                    this.getChildren().remove(button);
                });
                button.setMouseTransparent(true);
                fadeOut.play();
            }
        }
    }

    public void removeButton(ButtonType buttonType){
        if(this.getChildren().contains(buttons.get(buttonType))) {
            buttons.get(buttonType).setMouseTransparent(true);
            FadeTransition fadeOut = AnimationSetter.getFadeOutTransition(buttons.get(buttonType), ANIMATION_DURATION);
            fadeOut.setOnFinished(e -> {
                buttons.get(buttonType).setVisible(false);
                this.getChildren().remove(buttons.get(buttonType));
            });
            fadeOut.play();
        }
    }
}
