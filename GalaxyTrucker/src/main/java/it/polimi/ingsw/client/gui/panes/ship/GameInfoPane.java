package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.flightboard.GameLogPane;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GameInfoPane extends StackPane implements ViewLifeCycle {

    private ChangeListener<PlayerStateName> stateListener;
    private Label infoLabel;
    private final double FONT_SCALE_FATCTOR = 30.0;

    public GameInfoPane(){
        initialize();
        setupBindings();
    }


    @Override
    public void dispose() {
        GUIClientController.getInstance().getCurrentState().removeListener( stateListener);
    }

    @Override
    public void setupBindings() {
        stateListener = (obs, oldVal, newVal) -> {
            if(newVal!=null && !newVal.equals(oldVal)) {
                infoLabel.setText(newVal.getAction());
            }
        };
        GUIClientController.getInstance().getCurrentState().addListener(stateListener);
    }

    @Override
    public void initialize() {

        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        infoLabel = new Label();
        infoLabel.minWidthProperty().bind(this.widthProperty());
        infoLabel.maxWidthProperty().bind(this.widthProperty());
        infoLabel.minHeightProperty().bind(this.heightProperty());
        infoLabel.maxHeightProperty().bind(this.heightProperty());
        //infoLabel.setWrapText(true);
        infoLabel.setAlignment(javafx.geometry.Pos.CENTER);
        infoLabel.getStyleClass().add("info-label");
        infoLabel.setText(GUIClientController.getInstance().getCurrentState().getValue().getAction());

        addFontListener(infoLabel,FONT_SCALE_FATCTOR);

        this.getChildren().add(infoLabel);

    }

    private void addFontListener(Label label, double scalingFactor){
        this.widthProperty().addListener((observable, oldValue, newValue) -> {
            label.setFont(Font.font(label.getFont().getFamily(), FontWeight.BOLD, newValue.doubleValue()/scalingFactor));
        });
    }
}
