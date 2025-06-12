package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.DynamicPane;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.gamecontextbean.GameContextBeanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Card.Direction;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class StartingRocketBox extends Pane implements DynamicPane {

    private final int ROCKET_SPACING = 30;

    private final int yellowX = 0;
    private final int yellowY = 10;

    private final int redX = 40;
    private final int redY = 10;

    private final int blueX = 0;
    private final int blueY = 40;

    private final int greenX = 65;
    private final int greenY = 0;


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
        rockets.addListener(new ListChangeListener<RocketViewModel>() {
            @Override
            public void onChanged(Change<? extends RocketViewModel> c) {
                while (c.next()) {
                    if (c.wasRemoved()) {
                        List<RocketViewModel> removedRockets = new ArrayList<>(c.getRemoved());
                        Platform.runLater(() -> {
                            for (RocketViewModel rocket : removedRockets) {
                                getChildren().remove(viewModelViewMap.get(rocket));
                                viewModelViewMap.remove(rocket);
                            }
                        });
                    }
                    if (c.wasAdded()) {
                        List<RocketViewModel> addedRockets = new ArrayList<>(c.getAddedSubList());
                        Platform.runLater(() -> {
                            for (RocketViewModel rocket : addedRockets) {
                                RocketView rv = createRocket(rocket);
                                viewModelViewMap.put(rocket, rv);
                                getChildren().add(rv);
                            }
                        });
                    }
                }
            }
        });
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
            request.getStatusCodeProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.equals(StatusCode.OK)) {
                    showInfo("Rocket selected");
                } else {
                    showError("Error: " + newVal.toString());
                }
            });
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
}
