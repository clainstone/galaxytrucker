package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.panes.flightboard.DiceHBox;
import it.polimi.ingsw.client.gui.request.Request;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicReference;

public class ButtonPane extends VBox {

    private final double ANIMATION_DURATION = 500;
    private final double SPACING_RATIO = 10;
    private HashMap<ButtonType, Button> buttons = new HashMap<>();

/*================================CONSTRUCTORS AREA==================================*/
    public ButtonPane() {
        this.setAlignment(Pos.CENTER);
        this.spacingProperty().bind(this.heightProperty().divide(SPACING_RATIO));
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void addStopButton() {
        addButton(ButtonType.STOP, event -> {
            CommandGenerator.getInstance().stopCommand(new Request());
        });
    }

    public void addCheckShipButton() {
        addButton(ButtonType.CHECK_SHIP, event -> {
            CommandGenerator.getInstance().checkShipCommand(new Request());
        });
    }

    public void addYesAndNoButtons() {
        addButton(ButtonType.YES, event -> {
            CommandGenerator.getInstance().chooseCommand(new Request(), "yes");
        });
        addButton(ButtonType.NO, event -> {
            CommandGenerator.getInstance().chooseCommand(new Request(), "no");
        });
    }

    public void addCalculateButton() {
        addButton(ButtonType.CALCULATE, event -> {
            CommandGenerator.getInstance().calculateExposedConnectorsCommand(new Request());
        });
    }

    public void addDebugButton() {
        /*
        addButton(ButtonType.DEBUG, event -> {
            CommandGenerator.getInstance().loadDebugCommand(new Request());
        });
         */
    }

    public void addRollDiceButton() {
        addButton(ButtonType.ROLL_DICE, event -> {
            Request request = new Request();
            AtomicReference<ChangeListener<StatusCode>> wrapper = new AtomicReference<>();
            ChangeListener<StatusCode> listener = (obs, oldVal, newVal) -> {
                if (newVal.equals(StatusCode.OK)) {
                    DiceHBox diceHBox = new DiceHBox();
                    diceHBox.show();
                    removeButton(ButtonType.ROLL_DICE);
                    request.getStatusCodeProperty().removeListener(wrapper.get());
                }
            };
            wrapper.set(listener);
            request.getStatusCodeProperty().addListener(listener);
            CommandGenerator.getInstance().rollDiceCommand(request);
            event.consume();
        });
    }

    public void addShowDicesButton() {
        addButton(ButtonType.SHOW_DICE, event -> {
            DiceHBox diceHBox = new DiceHBox();
            diceHBox.show();
            event.consume();
        });
    }

    public void removeAllButtons() {
        for (Button button : buttons.values()) {
            if (this.getChildren().contains(button)) {
                this.getChildren().remove(button);
            }
        }
    }

    public void removeButton(ButtonType buttonType) {
        if (this.getChildren().contains(buttons.get(buttonType))) {
            this.getChildren().remove(buttons.get(buttonType));
        }
    }

    private void addButton(ButtonType buttonType, EventHandler<ActionEvent> eventHandler) {
        if (!this.getChildren().contains(buttons.get(buttonType))) {
            Button button = new Button(buttonType.getLabel());
            button.minWidthProperty().bind(this.widthProperty().divide(2));
            button.maxWidthProperty().bind(this.widthProperty().divide(2));
            button.setOnAction(eventHandler);
            buttons.put(buttonType, button);
            this.getChildren().add(button);
        }
    }


}
