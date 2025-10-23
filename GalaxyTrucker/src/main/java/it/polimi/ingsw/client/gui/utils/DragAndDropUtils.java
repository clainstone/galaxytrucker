package it.polimi.ingsw.client.gui.utils;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.request.Request;
import javafx.beans.value.ChangeListener;
import javafx.scene.SnapshotParameters;
import javafx.scene.input.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class DragAndDropUtils {

/*================================CONSTRUCTORS AREA==================================*/
    private DragAndDropUtils() {

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static void setOnDragDetected(Pane pane, TransferMode transferMode, DataFormat dataFormat, Function<Pane, String> contentCalculator) {
        pane.setOnDragDetected((e) -> {
            Dragboard db = pane.startDragAndDrop(transferMode);
            ClipboardContent content = new ClipboardContent();
            if (contentCalculator != null) content.put(dataFormat, contentCalculator.apply(pane));
            else content.put(dataFormat, "");
            db.setContent(content);
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);
            db.setDragView(pane.snapshot(parameters, null));
            db.setDragViewOffsetX(e.getX());
            db.setDragViewOffsetY(e.getY());
            pane.setOpacity(0);
            pane.setMouseTransparent(true);
            e.consume();
        });
    }

    public static void setOnDragOver(Pane pane, TransferMode requiredTransferMode, List<DataFormat> requiredDataFormat, Predicate<String> validator) {
        pane.setOnDragOver((e) -> {
            boolean canAccept;
            if (e.getGestureSource() != pane && requiredDataFormat.stream().anyMatch(d -> e.getDragboard().hasContent(d)) && e.getDragboard().getTransferModes().contains(requiredTransferMode)) {
                if (validator != null && !validator.test(e.getDragboard().getString())) {
                    e.consume();
                    return;
                }
                e.acceptTransferModes(requiredTransferMode);
            }
            e.consume();
        });
    }

    public static void setOnDragDropped(Pane pane, TriConsumer<Request, DragEvent, Pane> serverCallback,
                                        BiConsumer<Pane, DragEvent> positiveCallback, BiConsumer<Pane, DragEvent> negativeCallback, ArrayList<DataFormat> requiredDataFormats) {
        pane.setOnDragDropped((e) -> {
            if (requiredDataFormats.stream().anyMatch(d -> e.getDragboard().hasContent(d))) {
                e.setDropCompleted(true);
                Request request = new Request();
                AtomicReference<ChangeListener<StatusCode>> listenerRef = new AtomicReference<>();
                ChangeListener<StatusCode> stateListener = (obs, oldVal, newVal) -> {
                    if (newVal == StatusCode.BAD_REQUEST) {
                        negativeCallback.accept(pane, e);
                    } else if (newVal == StatusCode.OK) {
                        positiveCallback.accept(pane, e);
                    }
                    request.getStatusCodeProperty().removeListener(listenerRef.get());
                };
                listenerRef.set(stateListener);
                request.getStatusCodeProperty().addListener(stateListener);
                serverCallback.accept(request, e, pane);
            } else {
                e.setDropCompleted(false);
            }
        });
    }

//*================================SETTERS AREA==================================*/
    public static void setOnDragDone(Pane pane) {
        pane.setOnDragDone((e) -> {
            if (!e.isDropCompleted()) {
                pane.setOpacity(1);
                pane.setMouseTransparent(false);
            }
            e.consume();
        });
    }
}
