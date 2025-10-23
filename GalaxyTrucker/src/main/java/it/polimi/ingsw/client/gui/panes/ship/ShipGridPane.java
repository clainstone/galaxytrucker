package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.dataformat.GoodsMoveDataFormat;
import it.polimi.ingsw.client.gui.dataformat.MyDataFormats;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ComponentPane;
import it.polimi.ingsw.client.gui.panes.component.ItemPane;
import it.polimi.ingsw.client.gui.panes.component.ShipComponentView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.components.ShipComponentViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.ship.ShipGridViewModel;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.components.Coordinates;
import javafx.beans.property.ListProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.function.Consumer;

public class ShipGridPane extends GridPane implements ViewLifeCycle {
    private static final Logger logger = LogManager.getLogger(ShipGridPane.class);
    private final int X_OFFSET = 4;
    private final int Y_OFFSET = 5;
    private final int SHIP_MAX_WIDTH = 7;
    private final int SHIP_MAX_HEIGHT = 5;
    private final double CELL_WIDTH = 120.0;
    private final double CELL_HEIGHT = 120.0;
    private final double MARGIN_V = 32.0;
    private final double MARGIN_H = 37.0;
    private ShipGridViewModel model;
    private ListProperty<ShipComponentViewModel> shipComponents;
    private ListChangeListener<ShipComponentViewModel> shipComponentsListener;
    private HashMap<Coordinates, ComponentPane> componentsMap = new HashMap<>();
    private String nickname;

/*================================CONSTRUCTORS AREA==================================*/
    public ShipGridPane(String nickname) {
        this.nickname = nickname;
        this.hgapProperty().bind(this.widthProperty().multiply(4.0 / AppConstants.LEVEL_TWO_SHIPGRID_WIDTH));
        this.vgapProperty().bind(this.heightProperty().multiply(3.0 / AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT));
        this.setPadding(new Insets(0));

        initialize();
        setupBindings();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void removeShipClickActions() {
        for (ComponentPane pane : componentsMap.values()) {
            pane.setOnMouseClicked(null);
            pane.resetOnMouseClickedItemPanes();
        }
    }

    public void activateShipDeleteActions() {
        for (ComponentPane pane : componentsMap.values()) {
            setDeleteAction(pane);
        }
    }

    public void activateShipPopulateActions() {
        for (ComponentPane pane : componentsMap.values()) {
            setPopulateAction(pane);
        }
    }

    public void activateMoveGoodsActions() {
        System.out.println("activate move goods actions");
        for (ComponentPane pane : componentsMap.values()) {
            setMoveGoodsAction(pane);
        }
    }

    public void activateActivateActions() {
        for (ComponentPane pane : componentsMap.values()) {
            setActivateAction(pane);
        }
    }

    public void activateRemoveGoodsActions() {
        for (ComponentPane pane : componentsMap.values()) {
            setRemoveGoodsAction(pane);
        }
    }

    public void activateChooseClickActions() {
        for (ComponentPane pane : componentsMap.values()) {
            setChooseClickAction(pane);
        }
    }

//*================================SETTERS AREA==================================*/
    private void setUpClickCopyAndPut(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) handleSingleClick(event, componentPane);
            else if (event.getClickCount() == 2) handleDoubleClick(event, componentPane);
            event.consume();
        });

    }

    private void setChooseClickAction(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            if (!componentPane.isEmpty()) {
                String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                Request request = new Request();
                CommandGenerator.getInstance().selectShipFragmentCommand(request, xConverted, yConverted);
            }
            event.consume();
        });
    }

    private void setPopulateAction(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            System.out.println("clicked on a component");
            if (!componentPane.isEmpty()) {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                if (clipboard.hasContent(MyDataFormats.ALIEN_ADD)) {
                    AlienColor alienColor = (AlienColor) clipboard.getContent(MyDataFormats.ALIEN_ADD);
                    Request request = new Request();
                    CommandGenerator.getInstance().placeAlienCommand(request, xConverted, yConverted, alienColor.getCommandString());
                    event.consume();
                    MyDataFormats.clearClipboard();
                } else if (clipboard.hasContent(MyDataFormats.CREW_MEMBER_ADD)) {
                    Request request = new Request();
                    CommandGenerator.getInstance().placeHumanCommand(request, xConverted, yConverted);
                    event.consume();
                    MyDataFormats.clearClipboard();
                }
            }

        });
    }

    private void setMoveGoodsAction(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            System.out.println("clicked on a component to handle goods");
            if (!componentPane.isEmpty()) {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                componentPane.setMouseTransparent(true);
                if (clipboard.hasContent(MyDataFormats.GOODS_SET)) {
                    String index = (String) clipboard.getContent(MyDataFormats.GOODS_SET);
                    String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                    String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                    Request request = new Request();
                    System.out.println("sent command to add a good");
                    CommandGenerator.getInstance().moveGoodFromACardCommand(request, index, xConverted, yConverted);
                    MyDataFormats.clearClipboard();
                } else if (clipboard.hasContent(MyDataFormats.GOODS_MOVE)) {
                    GoodsMoveDataFormat goodsMoveDataFormat = (GoodsMoveDataFormat) clipboard.getContent(MyDataFormats.GOODS_MOVE);
                    String xConverted = goodsMoveDataFormat.getX();
                    String yConverted = goodsMoveDataFormat.getY();
                    String indexString = goodsMoveDataFormat.getIndex();

                    String thisXConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                    String thisYConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                    if (!(xConverted.equals(thisXConverted) && yConverted.equals(thisYConverted))) {
                        Request request = new Request();
                        CommandGenerator.getInstance().moveGoodInTheShipCommand(request, indexString, xConverted, yConverted, thisXConverted, thisYConverted);
                    }
                    MyDataFormats.clearClipboard();
                }
                componentPane.setMouseTransparent(false);
            }
            event.consume();
        });
        Consumer<ShipComponentView> callback = (shipComponentView) -> {
            for (ItemPane itemPane : shipComponentView.getItemPanes()) {
                itemPane.setOnMouseClicked(event -> {
                    Clipboard clipboard = Clipboard.getSystemClipboard();
                    if (!itemPane.isEmpty()) {
                        if (event.getClickCount() == 1) {
                            if (!clipboard.hasContent(MyDataFormats.GOODS_SET) && !clipboard.hasContent(MyDataFormats.GOODS_MOVE)) {
                                itemPane.setMouseTransparent(true);
                                ClipboardContent clipboardContent = new ClipboardContent();
                                int index = itemPane.getIndex();
                                index++;
                                String indexString = Integer.toString(index);
                                String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                                String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                                GoodsMoveDataFormat goodsMoveDataFormat = new GoodsMoveDataFormat(xConverted, yConverted, indexString);
                                clipboardContent.put(MyDataFormats.GOODS_MOVE, goodsMoveDataFormat);
                                clipboard.setContent(clipboardContent);
                                itemPane.setMouseTransparent(false);
                                event.consume();
                            }
                        } else if (event.getClickCount() == 2) {
                            itemPane.setMouseTransparent(true);
                            String indexString = Integer.toString(itemPane.getIndex() + 1);
                            String thisXConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                            String thisYConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                            Request request = new Request();
                            CommandGenerator.getInstance().removeGoodFromShipCommand(request, indexString, thisXConverted, thisYConverted);
                            MyDataFormats.clearClipboard();
                            itemPane.setMouseTransparent(false);
                            event.consume();
                        }
                    }

                });
            }
        };
        componentPane.setOnMouseClickedItemPanes(callback);
    }

    private void setDeleteAction(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            if (!componentPane.isEmpty()) {
                String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                Request request = new Request();
                CommandGenerator.getInstance().removeTileFromShipCommand(request, xConverted, yConverted);
            }
            event.consume();
        });
    }

    private void setRemoveGoodsAction(ComponentPane componentPane) {
        Consumer<ShipComponentView> callback = (shipComponentView) -> {
            for (ItemPane itemPane : shipComponentView.getItemPanes()) {
                itemPane.setOnMouseClicked(event -> {
                    if (!itemPane.isEmpty() && event.getClickCount() == 2) {
                        String indexString = Integer.toString(itemPane.getIndex() + 1);
                        String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                        String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                        Request request = new Request();
                        CommandGenerator.getInstance().removeGoodFromShipCommand(request, indexString, xConverted, yConverted);

                    }
                    event.consume();
                });
            }
        };
        componentPane.setOnMouseClickedItemPanes(callback);
    }

    private void setActivateAction(ComponentPane componentPane) {
        componentPane.setOnMouseClicked(event -> {
            if (!componentPane.isEmpty()) {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                if (!clipboard.hasContent(MyDataFormats.ACTIVATE)) {
                    ClipboardContent clipboardContent = new ClipboardContent();
                    int xConverted = xConverterReverse(componentPane.getCoordinates().getX());
                    int yConverted = yConverterReverse(componentPane.getCoordinates().getY());
                    clipboardContent.put(MyDataFormats.ACTIVATE, new Coordinates(xConverted, yConverted));
                    clipboard.setContent(clipboardContent);
                } else if (clipboard.hasContent(MyDataFormats.ACTIVATE)) {
                    Coordinates coordinates = (Coordinates) clipboard.getContent(MyDataFormats.ACTIVATE);
                    if (!coordinates.equals(componentPane.getCoordinates())) {
                        Request request = new Request();
                        String xConverted = Integer.toString(coordinates.getX());
                        String yConverted = Integer.toString(coordinates.getY());
                        String xConvertedEnd = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
                        String yConvertedEnd = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
                        System.out.println("xConverted: " + xConverted + " yConverted: " + yConverted + " xConvertedEnd: " + xConvertedEnd + " yConvertedEnd: " + yConvertedEnd);
                        CommandGenerator.getInstance().activateCommand(request, xConverted, yConverted, xConvertedEnd, yConvertedEnd);
                        MyDataFormats.clearClipboard();
                    }
                }
            }
            event.consume();
        });
    }

    private void createComponentPane() {
        for (int i = 0; i < SHIP_MAX_HEIGHT; i++) {
            for (int j = 0; j < SHIP_MAX_WIDTH; j++) {
                ComponentPane componentPane = new ComponentPane(new Coordinates(j, i));
                componentPane.setPickOnBounds(true);
                componentPane.minWidthProperty().bind(widthProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - MARGIN_H * 2)));
                componentPane.maxWidthProperty().bind(widthProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_WIDTH - MARGIN_H * 2)));
                componentPane.minHeightProperty().bind(heightProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - MARGIN_V * 2)));
                componentPane.maxHeightProperty().bind(heightProperty().multiply(CELL_WIDTH / (AppConstants.LEVEL_TWO_SHIPGRID_HEIGHT - MARGIN_V * 2)));
                componentsMap.put(new Coordinates(j, i), componentPane);
                setUpClickCopyAndPut(componentPane);
                this.add(componentPane, j, i);
            }
        }
    }

    private void handleSingleClick(MouseEvent event, ComponentPane componentPane) {
        if (componentPane.isEmpty()) emptyComponentPaneSingleClick(event, componentPane);
        else fullComponentPaneSingleClick(event, componentPane);
    }

    private void handleDoubleClick(MouseEvent event, ComponentPane componentPane) {
        if (!componentPane.isEmpty()) {
            Request request = new Request();
            String xConverted = Integer.toString(xConverterReverse(componentPane.getCoordinates().getX()));
            String yConverted = Integer.toString(yConverterReverse(componentPane.getCoordinates().getY()));
            CommandGenerator.getInstance().rotateTileCommand(request, xConverted, yConverted);
        }
    }

    private void emptyComponentPaneSingleClick(MouseEvent event, ComponentPane componentPane) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (clipboard.hasContent(MyDataFormats.COMPONENT_SET)) {
            Coordinates coordinates = componentPane.getCoordinates();
            Request request = new Request();
            String xConverted = Integer.toString(xConverterReverse(coordinates.getX()));
            String yConverted = Integer.toString(yConverterReverse(coordinates.getY()));

            logger.warn(xConverted + " " + yConverted);

            CommandGenerator.getInstance().placeTileCommand(request, xConverted, yConverted);
            MyDataFormats.clearClipboard();
        } else if (clipboard.hasContent(MyDataFormats.COMPONENT_PLACE_BOOKED)) {
            Coordinates coordinates = componentPane.getCoordinates();
            Request request = new Request();
            String xConverted = Integer.toString(xConverterReverse(coordinates.getX()));
            String yConverted = Integer.toString(yConverterReverse(coordinates.getY()));
            String index = (String) clipboard.getContent(MyDataFormats.COMPONENT_PLACE_BOOKED);
            CommandGenerator.getInstance().placeBookedTileCommand(request, index, xConverted, yConverted);
        }
    }

    private void fullComponentPaneSingleClick(MouseEvent event, ComponentPane componentPane) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent clipboardContent = new ClipboardContent();
        clipboardContent.put(MyDataFormats.COMPONENT_REMOVE, componentPane.getCoordinates());
        clipboard.setContent(clipboardContent);
    }

    private int xConverterReverse(int x) {
        return x + X_OFFSET;
    }

    private int yConverterReverse(int y) {
        return y + Y_OFFSET;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void dispose() {
        shipComponents.removeListener(shipComponentsListener);
    }

    @Override
    public void setupBindings() {
        shipComponentsListener = (c) -> {
            ArrayList<ShipComponentViewModel> added = new ArrayList<>();
            ArrayList<ShipComponentViewModel> removed = new ArrayList<>();
            while (c.next()) {
                if (c.wasAdded()) {
                    added.addAll(c.getAddedSubList());
                }
                if (c.wasRemoved()) {
                    removed.addAll(c.getRemoved());
                }
            }
            HashSet<ShipComponentViewModel> addedHashSet = new HashSet<>(added);
            HashSet<ShipComponentViewModel> removedHashSet = new HashSet<>(removed);

            HashSet<ShipComponentViewModel> effectiveAdded = new HashSet<>(addedHashSet);
            effectiveAdded.removeAll(removedHashSet);

            HashSet<ShipComponentViewModel> effectiveRemoved = new HashSet<>(removedHashSet);
            effectiveRemoved.removeAll(addedHashSet);

            for (ShipComponentViewModel shipComponent : effectiveAdded) {
                Coordinates coordinates = shipComponent.coordinatesProperty().get();
                if (coordinates != null) {
                    componentsMap.get(coordinates).replacePane(shipComponent.idProperty().get());
                }
            }
            for (ShipComponentViewModel shipComponent : effectiveRemoved) {
                Coordinates coordinates = shipComponent.coordinatesProperty().get();
                if (coordinates != null) {
                    componentsMap.get(coordinates).removePane();
                }
            }
        };
        shipComponents.addListener(shipComponentsListener);
    }

    @Override
    public void initialize() {
        model = GameViewModel.getInstance().getShipViewModel(nickname).observableGridProperty().get();
        shipComponents = model.tilesProperty();
        createComponentPane();
        for (ShipComponentViewModel shipComponent : shipComponents) {
            Coordinates coordinates = shipComponent.coordinatesProperty().get();
            if (coordinates != null)
                componentsMap.get(coordinates).replacePane(shipComponent.idProperty().get());
        }
    }
}
