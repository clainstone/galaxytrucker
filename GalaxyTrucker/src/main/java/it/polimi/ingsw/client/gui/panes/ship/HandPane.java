package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.MyDataFormats;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.utils.DragAndDropUtils;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerHandViewModel;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.DataFormat;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.apache.logging.log4j.util.TriConsumer;

import java.net.URL;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;


public class HandPane extends StackPane implements ViewLifeCycle {

    private final URL url = getClass().getResource("/graphic/hand/hand.png");
    private final double IMAGE_HEIGHT;
    private final double IMAGE_WIDTH;
    private final double REFERENCE_ELEMENT_WIDTH = 411;
    private Image image;
    private ImageView imageView;
    private PlayerHandViewModel model;
    private ObjectProperty<ShipComponentViewModel> currentTileProperty;
    private ComponentPane componentPane;
    private ChangeListener<ShipComponentViewModel> changeListener;
    private String nickname;


    public HandPane(String nickname) {
        this.nickname = nickname;
        model = GameViewModel.getInstance().getPlayerViewModel(nickname).playerHandProperty().get();
        currentTileProperty = model.currentTileProperty();
        image = new Image(url.toString());
        IMAGE_HEIGHT = image.getHeight();
        IMAGE_WIDTH = image.getWidth();
        imageView = new ImageView(image);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setCache(true);
        imageView.setScaleX(2);
        imageView.setScaleY(2.8);
        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(imageView);
        componentPane = new ComponentPane(null);
        componentPane.minWidthProperty().bind(this.widthProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_WIDTH));
        componentPane.maxWidthProperty().bind(this.widthProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_WIDTH));
        componentPane.minHeightProperty().bind(this.heightProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_HEIGHT));
        componentPane.maxHeightProperty().bind(this.heightProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_HEIGHT));

        componentPane.setStyle("-fx-border-width: 2; -fx-border-color: blue;");

        initialize();
        setupBindings();
        this.getChildren().add(componentPane);
    }

    @Override
    public void initialize() {
        if (currentTileProperty.get() != null) {
            componentPane.addPaneNoTransition(currentTileProperty.get().idProperty().get());
        }

    }

    @Override
    public void dispose() {
        currentTileProperty.removeListener(changeListener);
    }

    @Override
    public void setupBindings() {
        changeListener = (obs, oldVal, newVal) -> {
            if (newVal != null) {
                componentPane.addPane(newVal.idProperty().get());
            } else {
                componentPane.removePane();
            }
        };
        currentTileProperty.addListener(changeListener);
    }
}
