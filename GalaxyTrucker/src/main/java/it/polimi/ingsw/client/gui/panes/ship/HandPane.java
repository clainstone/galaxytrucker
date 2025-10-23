package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.dataformat.MyDataFormats;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerHandViewModel;
import it.polimi.ingsw.model.components.Coordinates;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.StackPane;

import java.net.URL;


public class HandPane extends StackPane implements ViewLifeCycle {


    private final int X_OFFSET = 4;
    private final int Y_OFFSET = 5;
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


/*================================CONSTRUCTORS AREA==================================*/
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
        imageView.setMouseTransparent(true);
        this.getChildren().add(imageView);
        componentPane = new ComponentPane(null);
        componentPane.minWidthProperty().bind(this.widthProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_WIDTH));
        componentPane.maxWidthProperty().bind(this.widthProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_WIDTH));
        componentPane.minHeightProperty().bind(this.heightProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_HEIGHT));
        componentPane.maxHeightProperty().bind(this.heightProperty().multiply(REFERENCE_ELEMENT_WIDTH / IMAGE_HEIGHT));
        initialize();
        setupBindings();
        setCopyAndPut(componentPane);
        this.getChildren().add(componentPane);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void removeShipClickActions() {
        setMouseTransparent(true);
    }

//*================================SETTERS AREA==================================*/
    private void setCopyAndPut(ComponentPane pane) {
        pane.setOnMouseClicked(event -> {
            if (!pane.isEmpty()) {
                if (event.getClickCount() == 2) {
                    Request request = new Request();
                    CommandGenerator.getInstance().bookTileCommand(request);
                    event.consume();
                } else {
                    Clipboard clipboard = Clipboard.getSystemClipboard();
                    ClipboardContent clipboardContent = new ClipboardContent();
                    clipboardContent.put(MyDataFormats.COMPONENT_SET, "");
                    clipboardContent.put(MyDataFormats.COMPONENT_REMOVE_FROM_HAND, "");
                    clipboard.setContent(clipboardContent);
                    event.consume();
                }
            } else {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                if (clipboard.hasContent(MyDataFormats.COMPONENT_REMOVE_FROM_HAND) || clipboard.hasContent(MyDataFormats.COMPONENT_SET)) {
                    event.consume();
                } else if (clipboard.hasContent(MyDataFormats.COMPONENT_REMOVE)) {
                    Coordinates coordinates = (Coordinates) clipboard.getContent(MyDataFormats.COMPONENT_REMOVE);

                    String xConverted = Integer.toString(xConverterReverse(coordinates.getX()));
                    String yConverted = Integer.toString(yConverterReverse(coordinates.getY()));

                    Request request = new Request();
                    CommandGenerator.getInstance().removeTileFromShipCommand(request, xConverted, yConverted);
                    event.consume();
                }
            }
        });
    }

    private int xConverterReverse(int x) {
        return x + X_OFFSET;
    }

    private int yConverterReverse(int y) {
        return y + Y_OFFSET;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void initialize() {
        if (currentTileProperty.get() != null) {
            componentPane.replacePane(currentTileProperty.get().idProperty().get());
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
                componentPane.replacePane(newVal.idProperty().get());
            } else {
                componentPane.removePane();
            }
        };
        currentTileProperty.addListener(changeListener);
    }


}
