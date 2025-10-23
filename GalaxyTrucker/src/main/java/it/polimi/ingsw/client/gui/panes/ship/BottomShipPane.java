package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.dataformat.MyDataFormats;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.component.ItemPane;
import it.polimi.ingsw.client.gui.panes.component.ItemPaneType;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Goods.Goods;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ListProperty;
import javafx.beans.property.MapProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;

public class BottomShipPane extends StackPane implements Disposable {

    private ItemPane brownAlien;
    private ItemPane purpleAlien;
    private ItemPane crewMember;
    private Rectangle rectangle;
    private MapProperty<Integer, Planet> planetMap;
    private ListProperty<Goods> goodsList;
    private HashMap<Integer, Button> planetButtonMap;
    private InvalidationListener planetMapListener;
    private InvalidationListener goodsListListener;
    private HBox hBox;
    private double WIDTH_RATIO = 1.5;
    private double HEIGHT_RATIO = 2;
    private double SPACING_RATIO = 20;
    private double TRANSITION_DURATION = 400;


/*================================CONSTRUCTORS AREA==================================*/
    public BottomShipPane() {
        this.setAlignment(Pos.CENTER);
        this.setVisible(false);
        this.setMouseTransparent(true);
        setUpRectangle();
    }


/*================================PUBBLIC METHODS AREA==================================*/
    public void showCrewBottomBar() {
        if (!GameViewModel.getInstance().isTrialProperty().get()) {
            brownAlien = new ItemPane();
            setDimensions(brownAlien);
            brownAlien.replacePane(ItemPaneType.BROWN_ALIEN);
            brownAlien.setOnMouseClicked(e -> {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                ClipboardContent clipboardContent = new ClipboardContent();
                clipboardContent.put(MyDataFormats.ALIEN_ADD, AlienColor.BROWN);
                clipboard.setContent(clipboardContent);
                e.consume();
            });
            hBox.getChildren().add(brownAlien);

            purpleAlien = new ItemPane();
            setDimensions(purpleAlien);
            purpleAlien.replacePane(ItemPaneType.PURPLE_ALIEN);
            purpleAlien.setOnMouseClicked(e -> {
                Clipboard clipboard = Clipboard.getSystemClipboard();
                ClipboardContent clipboardContent = new ClipboardContent();
                clipboardContent.put(MyDataFormats.ALIEN_ADD, AlienColor.PURPLE);
                clipboard.setContent(clipboardContent);
                e.consume();
            });
            hBox.getChildren().add(purpleAlien);
        }
        crewMember = new ItemPane();
        setDimensions(crewMember);
        crewMember.replacePane(ItemPaneType.HUMAN);
        crewMember.setOnMouseClicked(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent clipboardContent = new ClipboardContent();
            clipboardContent.put(MyDataFormats.CREW_MEMBER_ADD, "");
            clipboard.setContent(clipboardContent);
            e.consume();
        });
        hBox.getChildren().add(crewMember);
        show();
    }

    public void showPlanetBottomBar() {
        planetButtonMap = new HashMap<>();
        planetMap = GameContextBeanViewModel.getInstance().remainingPlanetProperty();
        for (int i = 0; i < planetMap.size(); i++) {
            if (planetMap.get(i) != null) {
                Button button = new Button();
                button.setUserData(Integer.toString(i + 1));
                switch (i) {
                    case 0:
                        button.setText("First");
                        break;
                    case 1:
                        button.setText("Second");
                        break;
                    case 2:
                        button.setText("Third");
                        break;
                    case 3:
                        button.setText("Fourth");
                        break;
                    case 4:
                        button.setText("Fifth");
                }
                setDimensions(button);
                button.setOnAction(e -> {
                    Request request = new Request();
                    CommandGenerator.getInstance().choosePlanetCommand(request, (String) button.getUserData());
                });
                planetButtonMap.put(i, button);
                hBox.getChildren().add(button);
            }
        }
        planetMapListener = observable -> {
            for (Button button : planetButtonMap.values()) {
                String index = (String) button.getUserData();
                int indexInt = Integer.parseInt(index) - 1;
                if (planetMap.get(indexInt) == null && hBox.getChildren().contains(button)) {
                    hBox.getChildren().remove(button);
                }
            }
        };
        GameContextBeanViewModel.getInstance().remainingPlanetProperty().addListener(planetMapListener);
        show();
    }

    public void showGoodsToLoad() {
        addGoods();
        goodsListListener = observable -> {
            addGoods();
        };
        goodsList.addListener(goodsListListener);
        show();
    }

    public void hideAndDeleteAll() {
        this.setMouseTransparent(true);
        this.setVisible(false);
        dispose();
        hBox.getChildren().clear();
    }

//*================================SETTERS AREA==================================*/
    private void setDimensions(Pane pane) {
        double ITEM_WIDTH = 6;
        double ITEM_HEIGHT = 1;
        pane.minWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        pane.minHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
        pane.maxWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        pane.maxHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
    }

    private void setDimensions(Button button) {
        double ITEM_WIDTH = 6;
        double ITEM_HEIGHT = 2;
        button.minWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        button.minHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
        button.maxWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        button.maxHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
    }

    private void addGoods() {
        hBox.getChildren().clear();
        PlayerViewModel playerViewModel = GameViewModel.getInstance().getPlayerViewModel(GUIClientController.getInstance().getNickname());
        goodsList = playerViewModel.goodsToLoadProperty();
        int index = 0;
        for (Goods goods : goodsList) {
            ItemPane itemPane = new ItemPane();
            itemPane.replacePane(goods);
            itemPane.setIndex(index + 1);
            setDimensions(itemPane);
            itemPane.setOnMouseClicked(e -> {
                ItemPane source = (ItemPane) e.getSource();
                Clipboard clipboard = Clipboard.getSystemClipboard();
                ClipboardContent clipboardContent = new ClipboardContent();
                String indexString = Integer.toString(source.getIndex());
                clipboardContent.put(MyDataFormats.GOODS_SET, indexString);
                System.out.println("copied " + source.getIndex() + " to clipboard : GOODS_SET");
                clipboard.setContent(clipboardContent);
                e.consume();
            });
            hBox.getChildren().add(itemPane);
            index++;
        }
    }

    private void show() {
        this.setMouseTransparent(false);
        this.setVisible(true);
    }

    private void setUpRectangle() {

        hBox = new HBox();
        hBox.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        hBox.getStyleClass().add("rectangle");
        hBox.setAlignment(Pos.CENTER);
        hBox.spacingProperty().bind(hBox.widthProperty().divide(SPACING_RATIO));
        hBox.minWidthProperty().bind(this.widthProperty().divide(WIDTH_RATIO));
        hBox.minHeightProperty().bind(this.heightProperty().divide(HEIGHT_RATIO));
        hBox.maxWidthProperty().bind(this.widthProperty().divide(WIDTH_RATIO));
        hBox.maxHeightProperty().bind(this.heightProperty().divide(HEIGHT_RATIO));
        this.getChildren().add(hBox);
    }


/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void dispose() {
        if (planetMapListener != null) {
            GameContextBeanViewModel.getInstance().remainingPlanetProperty().removeListener(planetMapListener);
        }
        if (goodsListListener != null) {
            goodsList.removeListener(goodsListListener);
        }
    }
}
