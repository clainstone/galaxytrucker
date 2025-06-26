package it.polimi.ingsw.client.gui.panes.ship;

import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.MyDataFormats;
import it.polimi.ingsw.client.gui.animation.AnimationSetter;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.component.ItemPane;
import it.polimi.ingsw.client.gui.panes.crew.AlienView;
import it.polimi.ingsw.client.gui.panes.crew.HumanView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Crew.AlienColor;
import javafx.animation.FadeTransition;
import javafx.beans.InvalidationListener;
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
    private HashMap<Integer, Button> planetButtonMap;
    private InvalidationListener planetMapListener;
    private HBox hBox;
    private double WIDTH_RATIO = 2;
    private double HEIGHT_RATIO = 2;
    private double SPACING_RATIO = 20;
    private double TRANSITION_DURATION = 400;


    public BottomShipPane() {
        this.setAlignment(Pos.CENTER);
        this.setOpacity(0);
        this.setMouseTransparent(true);
        setUpRectangle();
    }


    public void showCrewBottomBar() {
        if (!GameViewModel.getInstance().isTrialProperty().get()) {
            brownAlien = new ItemPane();
            setDimensions(brownAlien);
            brownAlien.addPaneNoTransition(AlienView.createAlienView(AlienColor.BROWN));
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
            purpleAlien.addPaneNoTransition(AlienView.createAlienView(AlienColor.PURPLE));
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
        crewMember.addPaneNoTransition(HumanView.createHumanView());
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

    private void show() {
        this.setMouseTransparent(true);
        FadeTransition fadeIn = AnimationSetter.getFadeInTransition(this, TRANSITION_DURATION);
        fadeIn.setOnFinished(e -> {
            this.setMouseTransparent(false);
        });
        fadeIn.play();
    }

    public void hideAndDeleteAll() {
        FadeTransition fadeOut = AnimationSetter.getFadeOutTransition(this, TRANSITION_DURATION);
        this.setMouseTransparent(true);
        fadeOut.setOnFinished(e -> {
            dispose();
            hBox.getChildren().clear();
        });
        fadeOut.play();
    }

    private void setDimensions(Pane pane) {
        double ITEM_WIDTH = 5;
        double ITEM_HEIGHT = 1;
        pane.minWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        pane.minHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
        pane.maxWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        pane.maxHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
    }

    private void setDimensions(Button button) {
        double ITEM_WIDTH = 6;
        double ITEM_HEIGHT = 2.5;
        button.minWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        button.minHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
        button.maxWidthProperty().bind(hBox.widthProperty().divide(ITEM_WIDTH));
        button.maxHeightProperty().bind(hBox.heightProperty().divide(ITEM_HEIGHT));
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

    @Override
    public void dispose() {
        if (planetMapListener != null) {
            GameContextBeanViewModel.getInstance().remainingPlanetProperty().removeListener(planetMapListener);
        }
    }
}
