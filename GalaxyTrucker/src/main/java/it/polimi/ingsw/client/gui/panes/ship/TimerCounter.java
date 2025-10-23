package it.polimi.ingsw.client.gui.panes.ship;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class TimerCounter extends StackPane {

    private static final int START_TIME = 10;
    private final IntegerProperty timeSeconds;
    private Timeline timeline;
    private Label timerLabel;

/*================================CONSTRUCTORS AREA==================================*/
    public TimerCounter() {
        timeSeconds = new SimpleIntegerProperty(START_TIME);
        createLabel();
        createTimeline();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void start() {
        timeline.play();
    }

    ;

    public void stop() {
        timeline.stop();
    }

    public void reset() {
        timeSeconds.set(START_TIME);
    }

    private void createLabel() {
        timerLabel = new Label();
        timerLabel.minWidthProperty().bind(this.widthProperty());
        timerLabel.maxWidthProperty().bind(this.widthProperty());
        timerLabel.minHeightProperty().bind(this.heightProperty());
        timerLabel.maxHeightProperty().bind(this.heightProperty());
        timerLabel.setTextFill(Color.WHITE);
        timerLabel.textProperty().bind(timeSeconds.asString());
        timerLabel.setFont(new Font("Arial", 50));
        timerLabel.setAlignment(Pos.CENTER);
        this.getChildren().add(timerLabel);
    }

    private void createTimeline() {
        timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);
        KeyFrame frame = new KeyFrame(Duration.seconds(1), event -> {
            int currentTime = timeSeconds.get();
            if (currentTime > 0) {
                timeSeconds.set(currentTime - 1);
            } else {
                timeline.stop();
            }
        });
        timeline.getKeyFrames().add(frame);
    }

}
