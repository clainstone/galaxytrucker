package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.MyDataFormats;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.timer.TimerView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.beans.property.IntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

public class TimerPositionPanes extends Pane implements Disposable {

    private static final Logger logger = LogManager.getLogger(TimerPositionPanes.class);

    private final ConcurrentHashMap<Integer, TimerPositionPane> timerPositionPanes;

    private final IntegerProperty model;
    private ChangeListener<Number> modelListener;
    private ChangeListener<StatusCode> timerChoiceStatusCodeListener;


    public TimerPositionPanes() {
        timerPositionPanes = new ConcurrentHashMap<>();
        model = GameContextBeanViewModel.getInstance().currentTimerPositionProperty();
        loadPositions();
    }


    private void loadPositions() {
        TimerPositionPane pane1 = new TimerPositionPane(1);
        createPositionPaneBindings(pane1, 843.0, 86.0);
        timerPositionPanes.put(1, pane1);
        setupDragAndDrop(pane1);
        pane1.setStyle("-fx-border-width: 2 ; -fx-border-color: red");
        if(model.get()==1) pane1.addTimer();
        this.getChildren().add(pane1);

        TimerPositionPane pane2 = new TimerPositionPane(2);
        createPositionPaneBindings(pane2, 932.0, 122.0);
        timerPositionPanes.put(2, pane2);
        setupDragAndDrop(pane2);
        pane2.setStyle("-fx-border-width: 2 ; -fx-border-color: blue");
        if(model.get()==2) pane2.addTimer();
        this.getChildren().add(pane2);

        TimerPositionPane pane3 = new TimerPositionPane(3);
        createPositionPaneBindings(pane3, 987.0, 203.0);
        timerPositionPanes.put(3, pane3);
        setupDragAndDrop(pane3);
        setupListener();
        pane3.setStyle("-fx-border-width: 2 ; -fx-border-color: green");
        if(model.get()==3) pane3.addTimer();
        this.getChildren().add(pane3);
        logger.debug("TimerPositionPanes loadPositions");
    }

    private void createPositionPaneBindings(Pane pane, double x, double y) {

        pane.translateXProperty().bind(this.widthProperty().multiply(x / AppConstants.LEVEL_TWO_BOARD_WIDTH).subtract(pane.widthProperty().divide(2)));
        pane.translateYProperty().bind(this.heightProperty().multiply(y / AppConstants.LEVEL_TWO_BOARD_HEIGHT).subtract(pane.heightProperty().divide(2)).subtract(pane.heightProperty().divide(4)));

        pane.minWidthProperty().bind(this.widthProperty().multiply(80.0 / AppConstants.LEVEL_TWO_BOARD_WIDTH));
        pane.minHeightProperty().bind(this.heightProperty().multiply(160.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));
        pane.maxWidthProperty().bind(this.widthProperty().multiply(80.0/ AppConstants.LEVEL_TWO_BOARD_WIDTH));
        pane.maxHeightProperty().bind(this.heightProperty().multiply(160.0 / AppConstants.LEVEL_TWO_BOARD_HEIGHT));

    }


    private void setupListener() {
        modelListener = (obs, oldVal, newVal) -> {
            logger.debug("TimerPositionPanes modelListener newVal: " + newVal);
            if(newVal!=null) {
                if ( oldVal.intValue() != 0) {
                    TimerPositionPane previous = timerPositionPanes.get(oldVal.intValue());
                    TimerPositionPane current = timerPositionPanes.get(newVal.intValue());

                    previous.setMouseTransparent(true);
                    current.setMouseTransparent(true);
                    FadeTransition previousFadeTransition = previous.getFadeOut();
                    FadeTransition currentFadeTransition = current.getFadeIn();
                    ParallelTransition parallelTransition = new ParallelTransition(previousFadeTransition, currentFadeTransition);
                    parallelTransition.setOnFinished((e) -> {
                        previous.removeTimer();
                        previous.setMouseTransparent(false);
                        current.setMouseTransparent(false);
                    });
                    parallelTransition.play();
                } else {
                    TimerPositionPane current = timerPositionPanes.get(newVal.intValue());
                    current.setMouseTransparent(true);
                    FadeTransition currentFadeTransition = current.getFadeIn();
                    currentFadeTransition.setOnFinished((e) -> {
                        current.setMouseTransparent(false);
                    });
                    currentFadeTransition.play();
                }
            }
        };
        model.addListener(modelListener);
    }

    private void setupDragAndDrop(TimerPositionPane timerPositionPane) {

        timerPositionPane.setOnDragDetected((e, pane) -> {
            if (pane.getOrdinal() != 3 && pane.getOrdinal()==model.get()) {
                //suspendBindings();
                Dragboard db = pane.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent clipboardContent = new ClipboardContent();
                TimerView timerView = pane.getTimerView();
                clipboardContent.put(MyDataFormats.TIMER_FORMAT, pane.getOrdinal());
                db.setContent(clipboardContent);
                //db.setDragView(timerView.getImageView().getImage());
                SnapshotParameters parameters = new SnapshotParameters();
                parameters.setFill(Color.TRANSPARENT);
                db.setDragView(timerPositionPane.snapshot(parameters, null));
                db.setDragViewOffsetX(e.getX());
                db.setDragViewOffsetY(e.getY());
                pane.makeInvisible();
            }
            e.consume();
        });

        timerPositionPane.setOnDragOver((e, pane) -> {

            if (e.getDragboard().hasContent(MyDataFormats.TIMER_FORMAT) && !e.getGestureSource().equals(pane) && e.getDragboard().getTransferModes().contains(TransferMode.MOVE)) {
                logger.debug("TimerPositionPanes setupDragAndDrop onDragOver pane: " + pane.getOrdinal());
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });

        timerPositionPane.setOnDragDropped((e, pane) -> {
            if (e.getDragboard().getContent(MyDataFormats.TIMER_FORMAT).equals(pane.getOrdinal() - 1)) {
                e.setDropCompleted(true);
                logger.debug("haloa");
                //pane.addTimer();
                //pane.makeVisible();
                Request request = new Request();

                timerChoiceStatusCodeListener = (obs, oldVal, newVal) -> {
                    if (newVal.equals(StatusCode.OK)) {
                        //Ok nothing toi perform, optimistic logic
                        logger.debug("Status code OK");
                    } else {
                        //Rollback logic
                        //pane.makeInvisible();
                        //pane.removeTimer();
                        int sourceOrdinal = (Integer) e.getDragboard().getContent(MyDataFormats.TIMER_FORMAT);
                        TimerPositionPane source = timerPositionPanes.get(sourceOrdinal);
                        //source.addTimer();
                        //source.makeVisible();
                        //resumeBindings();
                        logger.debug("Status code not OK");
                    }
                    request.getStatusCodeProperty().removeListener(timerChoiceStatusCodeListener);
                };
                request.getStatusCodeProperty().addListener(timerChoiceStatusCodeListener);
                CommandGenerator.getInstance().startTimerCommand(request);
                //resumeBindings();
                e.consume();
            } else {
                AnimationSetter.labelAnimation(pane, new Label("You can't start the timer on the previous position"));
                logger.debug("Failed");
                e.setDropCompleted(false);
                //resumeBindings();
                e.consume();
            }
        });

        timerPositionPane.setOnDragDone((e, pane) -> {
            if (!e.isDropCompleted()) {
                logger.debug("TimerPositionPanes setupDragAndDrop onDragDone");
                pane.makeVisible();
            }
            else{
                //pane.makeInvisible();
                //pane.removeTimer();
                logger.debug("TimerPositionPanes setupDragAndDrop onDragDone removeTimer");
            }
            logger.debug("TimerPositionPanes setupDragAndDrop onDragDone e.isDropCompleted: " + e.isDropCompleted());
            logger.debug("ORDINAL "+ pane.getOrdinal() );
            e.consume();
        });

        logger.debug("TimerPositionPanes setupDragAndDrop");

    }

    private void suspendBindings() {
        model.removeListener(modelListener);
    }

    private void resumeBindings() {
        model.addListener(modelListener);
    }


    @Override
    public void dispose() {
        model.removeListener(modelListener);
    }
}
