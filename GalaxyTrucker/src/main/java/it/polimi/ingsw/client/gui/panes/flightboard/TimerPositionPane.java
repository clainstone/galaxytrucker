package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.timer.TimerView;
import javafx.animation.FadeTransition;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

import java.util.function.BiConsumer;

public class TimerPositionPane extends StackPane implements ViewLifeCycle {

    private final int FADE_DURATION = 1000;
    private TimerView timerView;
    private int ordinal;
    private FadeTransition fadeIn;
    private FadeTransition fadeOut;
    private BiConsumer<MouseEvent, TimerPositionPane> onDragDetected;
    private BiConsumer<DragEvent, TimerPositionPane> onDragOver;
    private BiConsumer<DragEvent, TimerPositionPane> onDragDropped;
    private BiConsumer<DragEvent, TimerPositionPane> onDragDone;


/*================================CONSTRUCTORS AREA==================================*/
    public TimerPositionPane(int ordinal) {
        this.ordinal = ordinal;
        initialize();
        setupBindings();


    }


/*================================PUBBLIC METHODS AREA==================================*/
    public void addTimer() {
        timerView = new TimerView();
        timerView.minWidthProperty().bind(this.widthProperty());
        timerView.minHeightProperty().bind(this.heightProperty());
        timerView.maxWidthProperty().bind(this.widthProperty());
        timerView.maxHeightProperty().bind(this.heightProperty());
        this.getChildren().add(timerView);
    }

    public void removeTimer() {
        this.getChildren().remove(timerView);
    }

    public void makeVisible() {
        timerView.setOpacity(1);
        this.setMouseTransparent(false);
    }

    public void makeInvisible() {
        timerView.setOpacity(0);
        this.setMouseTransparent(true);
    }

/*================================GETTERS AREA==================================*/
    public FadeTransition getFadeIn() {
        fadeIn = new FadeTransition(javafx.util.Duration.millis(FADE_DURATION), timerView);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        return fadeIn;
    }

    public FadeTransition getFadeOut() {
        fadeOut = new FadeTransition(javafx.util.Duration.millis(FADE_DURATION), timerView);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        return fadeOut;
    }

    public Integer getOrdinal() {
        return ordinal;
    }

    public TimerView getTimerView() {
        return timerView;
    }

//*================================SETTERS AREA==================================*/
    public void setOnDragOver(BiConsumer<DragEvent, TimerPositionPane> onDragOver) {
        this.onDragOver = onDragOver;
    }

    public void setOnDragDetected(BiConsumer<MouseEvent, TimerPositionPane> onDragDetected) {
        this.onDragDetected = onDragDetected;
    }

    public void setOnDragDropped(BiConsumer<DragEvent, TimerPositionPane> onDragDropped) {
        this.onDragDropped = onDragDropped;
    }

    public void setOnDragDone(BiConsumer<DragEvent, TimerPositionPane> onDragDone) {
        this.onDragDone = onDragDone;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimerPositionPane that = (TimerPositionPane) o;
        return ordinal == that.ordinal;
    }


    @Override
    public void dispose() {

    }

    @Override
    public void setupBindings() {
        this.setOnDragDetected((e) -> {
            if (onDragDetected != null) onDragDetected.accept(e, this);
        });

        this.setOnDragOver((e) -> {
            if (onDragOver != null) onDragOver.accept(e, this);
        });

        this.setOnDragDropped((e) -> {
            if (onDragDropped != null) onDragDropped.accept(e, this);
        });

        this.setOnDragDone((e) -> {
            if (onDragDone != null) onDragDone.accept(e, this);
        });
        this.setPickOnBounds(false);
    }

    @Override
    public void initialize() {
        //this.setStyle("-fx-border-width: 2px; -fx-border-color: red;");
        timerView = new TimerView();
        timerView.minWidthProperty().bind(this.widthProperty());
        timerView.minHeightProperty().bind(this.heightProperty());
        timerView.maxWidthProperty().bind(this.widthProperty());
        timerView.maxHeightProperty().bind(this.heightProperty());
        timerView.setOpacity(0);
        timerView.setPickOnBounds(false);
        this.getChildren().add(timerView);
    }
}
