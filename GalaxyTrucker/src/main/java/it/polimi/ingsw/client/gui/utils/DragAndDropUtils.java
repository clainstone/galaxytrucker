package it.polimi.ingsw.client.gui.utils;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.panes.component.ItemPane;
import it.polimi.ingsw.client.gui.request.Request;
import javafx.beans.value.ChangeListener;
import javafx.scene.SnapshotParameters;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class DragAndDropUtils {

    private DragAndDropUtils() {

    }

    public static void setOnDragDetected(ItemPane pane, TransferMode transferMode, DataFormat dataFormat, Function<Pane, String> contentCalculator) {
        pane.setOnDragDetected((e) -> {
            Dragboard db = pane.startDragAndDrop(transferMode);
            ClipboardContent content = new ClipboardContent();
            content.put(dataFormat, contentCalculator.apply(pane));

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

    public static void setOnDragOver(ItemPane pane, TransferMode requiredTransferMode, DataFormat requiredDataFormat, Predicate<String> validator) {
        pane.setOnDragOver((e) -> {
            boolean canAccept;
            if (e.getGestureSource() != pane && e.getDragboard().hasContent(requiredDataFormat) && e.getDragboard().getTransferModes().contains(requiredTransferMode)) {
                if (validator != null && !validator.test(e.getDragboard().getString())) {
                    e.consume();
                    return;
                }
                e.acceptTransferModes(requiredTransferMode);
            }
            e.consume();
        });
    }

    public static void setOnDragDropped(ItemPane itemPane, Consumer<Request> serverCallback, DataFormat requiredDataFormat) {
        itemPane.setOnDragDropped((e) -> {
            if (e.getDragboard().hasContent(requiredDataFormat)) {
                e.setDropCompleted(true);
                Request request = new Request();
                AtomicReference<ChangeListener<StatusCode>> listenerRef = new AtomicReference<>();
                ChangeListener<StatusCode> stateListener = (obs, oldVal, newVal) -> {
                    request.getStatusCodeProperty().removeListener(listenerRef.get());
                };
                listenerRef.set(stateListener);
                request.getStatusCodeProperty().addListener(stateListener);
                serverCallback.accept(request);
            } else {
                e.setDropCompleted(false);
            }
        });
    }

    public static void setOnDragDone(ItemPane itemPane) {
        itemPane.setOnDragDone((e) -> {
            if (!e.isDropCompleted()) {
                itemPane.setOpacity(1);
                itemPane.setMouseTransparent(false);
            }
            e.consume();
        });
    }
}
