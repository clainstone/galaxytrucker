package it.polimi.ingsw.client.gui.panes.component;

import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import javafx.beans.value.ChangeListener;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public abstract class ShipComponentView extends StackPane {

    protected ConcurrentHashMap<Integer, ItemPane> itemPaneMap = new ConcurrentHashMap<>();
    Logger logger = LogManager.getLogger(ShipComponentView.class);
    private Image frontImage;
    private ImageView frontImageView;
    private Image backImage;
    private ImageView backImageView;
    private GridPane gridPane = new GridPane();
    private ChangeListener<Number> rotateListener;
    private ShipComponentViewModel viewModel;
    private boolean isFrontShown;


/*================================CONSTRUCTORS AREA==================================*/
    public ShipComponentView(ShipComponentViewModel viewModel) {
        isFrontShown = true;
        backImage = new Image(viewModel.getBackImagePath());
        backImageView = new ImageView(backImage);
        backImageView.setSmooth(true);
        backImageView.setCache(true);
        backImageView.fitWidthProperty().bind(this.widthProperty());
        backImageView.fitHeightProperty().bind(this.heightProperty());

        this.viewModel = viewModel;
        frontImage = new Image(viewModel.imagePathProperty().get());
        initializeComponent();
        setupComponentBindings();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ItemPane getComponent(int index) {
        return itemPaneMap.get(index);
    }

    public void initializeComponent() {

        frontImageView = new ImageView(frontImage);
        frontImageView.setSmooth(true);
        frontImageView.setCache(true);

        frontImageView.setRotate(viewModel.rotationAngleProperty().get());
        if (viewModel.rotationAngleProperty().get() == 0 || viewModel.rotationAngleProperty().get() == 180 ||
                viewModel.rotationAngleProperty().get() == 360) {
            frontImageView.fitWidthProperty().bind(this.widthProperty());
            frontImageView.fitHeightProperty().bind(this.heightProperty());
        } else {
            frontImageView.fitWidthProperty().bind(this.heightProperty());
            frontImageView.fitHeightProperty().bind(this.widthProperty());
        }
        createItemsPane();
        this.getChildren().add(frontImageView);

        gridPane.minWidthProperty().bind(this.widthProperty());
        gridPane.minHeightProperty().bind(this.heightProperty());
        gridPane.maxWidthProperty().bind(this.widthProperty());
        gridPane.maxHeightProperty().bind(this.heightProperty());

        gridPane.add(itemPaneMap.get(0), 0, 0);
        gridPane.add(itemPaneMap.get(1), 1, 0);
        gridPane.add(itemPaneMap.get(2), 0, 1);
        gridPane.add(itemPaneMap.get(3), 1, 1);
        for (Pane pane : itemPaneMap.values()) {
            pane.minWidthProperty().bind(gridPane.widthProperty().divide(2));
            pane.minHeightProperty().bind(gridPane.heightProperty().divide(2));
            pane.maxWidthProperty().bind(gridPane.widthProperty().divide(2));
            pane.maxHeightProperty().bind(gridPane.heightProperty().divide(2));
        }
        setupGridConstraints();
        gridPane.setHgap(0);
        gridPane.setVgap(0);

        this.getChildren().add(gridPane);
    }

    public void setupComponentBindings() {
        rotateListener = (obs, oldVal, newVal) -> {
            int diff = newVal.intValue() - oldVal.intValue();
            if (diff != 0) {
                frontImageView.setRotate(frontImageView.getRotate() + diff);
                if (newVal.intValue() == 0 || newVal.intValue() == 180 ||
                        newVal.intValue() == 360) {
                    frontImageView.fitWidthProperty().unbind();
                    frontImageView.fitHeightProperty().unbind();
                    frontImageView.fitWidthProperty().bind(this.widthProperty());
                    frontImageView.fitHeightProperty().bind(this.heightProperty());
                } else {
                    frontImageView.fitWidthProperty().unbind();
                    frontImageView.fitHeightProperty().unbind();
                    frontImageView.fitWidthProperty().bind(this.heightProperty());
                    frontImageView.fitHeightProperty().bind(this.widthProperty());
                }
            }
        };
        viewModel.rotationAngleProperty().addListener(rotateListener);
    }

    public void dispose() {
        viewModel.rotationAngleProperty().removeListener(rotateListener);
    }

    public void showBack() {
        if (this.getChildren().contains(frontImageView)) {
            this.getChildren().remove(frontImageView);
            this.getChildren().add(backImageView);
        }
    }

    public void showFront() {
        if (this.getChildren().contains(backImageView)) {
            this.getChildren().remove(backImageView);
            this.getChildren().add(frontImageView);
        }
    }

/*================================GETTERS AREA==================================*/
    public Image getFrontImage() {
        return frontImage;
    }

    public ArrayList<ItemPane> getItemPanes() {
        return new ArrayList<>(itemPaneMap.values());
    }

//*================================SETTERS AREA==================================*/
    public void setItemContainersTransparent(boolean transparent) {
        for (Pane pane : itemPaneMap.values()) {
            pane.setMouseTransparent(transparent);
        }
    }

    private void setupGridConstraints() {
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setHalignment(HPos.CENTER);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setHalignment(HPos.CENTER);
        gridPane.getColumnConstraints().addAll(col1, col2);
        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);
        row1.setValignment(VPos.CENTER);
        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(50);
        row2.setValignment(VPos.CENTER);
        gridPane.getRowConstraints().addAll(row1, row2);

    }

    private void createItemsPane() {
        itemPaneMap.put(0, new ItemPane(0, 0, 0));
        itemPaneMap.put(1, new ItemPane(0, 1, 1));
        itemPaneMap.put(2, new ItemPane(1, 0, 2));
        itemPaneMap.put(3, new ItemPane(1, 1, 3));
    }
}
