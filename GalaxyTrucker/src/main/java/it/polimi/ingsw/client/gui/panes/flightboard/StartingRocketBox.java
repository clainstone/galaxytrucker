package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

public class StartingRocketBox extends Pane implements DynamicPane, Disposable {

    private final int ROCKET_SPACING = 30;

    private final int yellowX = 0;
    private final int yellowY = 10;

    private final int redX = 40;
    private final int redY = 10;

    private final int blueX = 0;
    private final int blueY = 40;

    private final int greenX = 65;
    private final int greenY = 0;

    ChangeListener<StatusCode> rocketChoiceStatusCodeListener;
    ListChangeListener<RocketViewModel> rocketsListChangeListener;

    private ObservableList<RocketViewModel> rockets;
    private HashMap<RocketViewModel, RocketView> viewModelViewMap;


    public StartingRocketBox() {
        rockets = GameContextBeanViewModel.getInstance().remainingRocketColorProperty();
        viewModelViewMap = new HashMap<>();

        setupBindings();
    }

    private void setupBindings() {
        for (RocketViewModel rocket : rockets) {
            RocketView rv = createRocket(rocket);

            viewModelViewMap.put(rocket, rv);
            getChildren().add(rv);
        }
        rocketsListChangeListener = c -> {
            ArrayList<RocketViewModel> added = new ArrayList<>();
            ArrayList<RocketViewModel> removed = new ArrayList<>();
            while (c.next()) {
                if(c.wasAdded()){
                    added.addAll(c.getAddedSubList());
                }
                if(c.wasRemoved()){
                    removed.addAll(c.getRemoved());
                }
            }
            Platform.runLater(() -> {
                HashSet<RocketViewModel> addedHashSet = new HashSet<>(added);
                HashSet<RocketViewModel> removedHashSet = new HashSet<>(removed);

                HashSet<RocketViewModel> effectiveAdded = new HashSet<>(addedHashSet);
                effectiveAdded.removeAll(removedHashSet);
                HashSet<RocketViewModel> effectiveRemoved = new HashSet<>(removedHashSet);
                effectiveRemoved.removeAll(addedHashSet);

                for(RocketViewModel rocket : effectiveAdded){
                    RocketView rv = createRocket(rocket);
                    viewModelViewMap.put(rocket, rv);
                    getChildren().add(rv);
                }
                for(RocketViewModel rocket : effectiveRemoved){
                    RocketView rv = viewModelViewMap.get(rocket);
                    getChildren().remove(rv);
                    viewModelViewMap.remove(rocket);
                }
            });
        };
        rockets.addListener(rocketsListChangeListener);
    }


    private RocketView createRocket(RocketViewModel rocket) {
        RocketView rv = new RocketView(rocket);
        switch (rocket.getRocketColor()) {
            case YELLOW:
                rv.setLayoutX(yellowX);
                rv.setLayoutY(yellowY);
                break;
            case RED:
                rv.setLayoutX(redX);
                rv.setLayoutY(redY);
                break;
            case BLUE:
                rv.setLayoutX(blueX);
                rv.setLayoutY(blueY);
                break;
            case GREEN:
                rv.setLayoutX(greenX);
                rv.setLayoutY(greenY);
        }
        rv.setOnClickDetectedCallback((e) -> {
            Request request = new Request();
            rocketChoiceStatusCodeListener = (obs, oldVal, newVal) -> {
                if (newVal.equals(StatusCode.OK)) {
                    showInfo("Rocket selected");
                } else {
                    showError("Error: " + newVal.toString());
                }
                request.getStatusCodeProperty().removeListener(rocketChoiceStatusCodeListener);
            };
            request.getStatusCodeProperty().addListener(rocketChoiceStatusCodeListener);
            CommandGenerator.getInstance().chooseRocketCommand(request, rv.getRocketColorString());
        });
        rv.setVisible(true);
        return rv;
    }

    @Override
    public void showError(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.showAndWait();
        });
    }

    @Override
    public void showInfo(String text) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(text);
            alert.show();
        });
    }

    @Override
    public void showConfirmationDialog(Consumer<Boolean> callback, String title, String... choices) {

    }

    @Override
    public TranslateTransition translate(Direction direction, boolean wasCurrentPane) {
        return null;
    }

    @Override
    public void dispose() {
        rockets.removeListener(rocketsListChangeListener);
    }
}
