package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.client.gui.panes.Disposable;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.rocket.RocketView;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.LightPlayerViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Player.RocketColor;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class FlightRoutePane extends AnchorPane implements ViewLifeCycle {

    private final int TRIAL_MAX_POS = 18;
    private final int LEVEL_TWO_MAX_POS = 24;
    private final HashMap<Integer, RocketPositionPane> rocketPositionPaneHashMap;
    private final CopyOnWriteArrayList<LightPlayerViewModel> playersOrderList;
    private ListChangeListener<LightPlayerViewModel> playersOrderListListener;
    private ChangeListener<Number> playerPositionListener;
    private HashMap<Integer, String> startingPos = new HashMap<>();

    public FlightRoutePane() {
        rocketPositionPaneHashMap = new HashMap<>();
        playersOrderList = new CopyOnWriteArrayList<>();
        if(GameViewModel.getInstance().isTrialProperty().get()){
            startingPos.put(1,"1");
            startingPos.put(17,"2");
            startingPos.put(16,"3");
            startingPos.put(15,"4");
        }
        else{
            startingPos.put(1,"1");
            startingPos.put(22,"2");
            startingPos.put(20,"3");
            startingPos.put(19,"4");
        }
        initialize();
        setupBindings();
    }

    @Override
    public void initialize() {
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            for (RocketPositionPanePosition position : PositionsLoader.getInstance().getPositionsTrial().values()) {
                createPositionPane(position);
            }
        } else {
            for (RocketPositionPanePosition position : PositionsLoader.getInstance().getPositionsLevelTwo().values()) {
                createPositionPane(position);
            }
        }

        HashSet<LightPlayerViewModel> players = new HashSet<>(FlightRouteViewModel.getInstance().playersOrderListProperty().get());
        addToObservableList(players);
    }

    @Override
    public void setupBindings() {
        playersOrderListListener = (c)->{
            ArrayList<LightPlayerViewModel> added = new ArrayList<>();
            ArrayList<LightPlayerViewModel> removed = new ArrayList<>();
            while (c.next()) {
                if (c.wasAdded()) {
                    added.addAll(c.getAddedSubList());
                }
                if (c.wasRemoved()) {
                    removed.addAll(c.getRemoved());
                }
            }
                HashSet<LightPlayerViewModel> addedHashSet = new HashSet<>(added);
                HashSet<LightPlayerViewModel> removedHashSet = new HashSet<>(removed);

                HashSet<LightPlayerViewModel> effectiveAdded = new HashSet<>(addedHashSet);
                effectiveAdded.removeAll(removedHashSet);
                HashSet<LightPlayerViewModel> effectiveRemoved = new HashSet<>(removedHashSet);
                effectiveRemoved.removeAll(addedHashSet);

                addToObservableList(effectiveAdded);
                removeFromObservableList(effectiveRemoved);
        };
        FlightRouteViewModel.getInstance().playersOrderListProperty().addListener(playersOrderListListener);
    }

    @Override
    public void dispose() {
        FlightRouteViewModel.getInstance().playersOrderListProperty().removeListener(playersOrderListListener);
    }

    private void createPositionPane(RocketPositionPanePosition positionPanePosition) {
        RocketPositionPane rocketPositionPane = new RocketPositionPane(positionPanePosition.getOrdinal());
        rocketPositionPane.translateXProperty().bind(this.widthProperty().multiply(positionPanePosition.getValue_x()).subtract(rocketPositionPane.widthProperty().divide(2)));
        rocketPositionPane.translateYProperty().bind(this.heightProperty().multiply(positionPanePosition.getValue_y()).subtract(rocketPositionPane.heightProperty().divide(2)));
        rocketPositionPaneHashMap.put(positionPanePosition.getOrdinal(), rocketPositionPane);
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            rocketPositionPane.minWidthProperty().bind(this.widthProperty().multiply(39.0 / 985));
            rocketPositionPane.minHeightProperty().bind(this.heightProperty().multiply(39.0 / 546));
            rocketPositionPane.maxWidthProperty().bind(this.widthProperty().multiply(39.0 / 985));
            rocketPositionPane.maxHeightProperty().bind(this.heightProperty().multiply(39.0 / 546));
        } else {
            rocketPositionPane.minWidthProperty().bind(this.widthProperty().multiply(39.0 / 1055));
            rocketPositionPane.minHeightProperty().bind(this.heightProperty().multiply(39.0 / 639));
            rocketPositionPane.maxWidthProperty().bind(this.widthProperty().multiply(39.0 / 1055));
            rocketPositionPane.maxHeightProperty().bind(this.heightProperty().multiply(39.0 / 639));
        }
        //rocketPositionPane.setStyle("-fx-border-color: red;fx-border-width: 8px;fx-border-style: solid;");
        this.getChildren().add(rocketPositionPane);
    }

    private void addToObservableList(Set<LightPlayerViewModel> players) {
        for (LightPlayerViewModel player : players) {
            int effectivePos;
            if (GameViewModel.getInstance().isTrialProperty().get()) {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), TRIAL_MAX_POS);
            } else {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), LEVEL_TWO_MAX_POS);
            }
            RocketPositionPane rocketPositionPane = rocketPositionPaneHashMap.get(effectivePos);
            if (rocketPositionPane != null) {
                RocketColor color = LocalModel.getInstance().getGame().getPlayerByNickname(player.playerNameProperty().get()).getRocketColor();
                if (color != null) {
                    RocketView rocketViewToAdd = new RocketView(new RocketViewModel(color));
                    rocketPositionPane.addRocketView(rocketViewToAdd);
                } else
                    throw new IllegalStateException("Player " + player.playerNameProperty().get() + " has no rocket");
                playersOrderList.add(player);
                playerPositionListener = (obs, oldVal, newVal) -> {

                    if (newVal != null && newVal.intValue() != oldVal.intValue()) {
                        int oldPos;
                        int newPos;
                        if (GameViewModel.getInstance().isTrialProperty().get()) {
                            oldPos = Math.floorMod(oldVal.intValue(), TRIAL_MAX_POS);
                            newPos = Math.floorMod(newVal.intValue(), TRIAL_MAX_POS);
                        } else {
                            oldPos = Math.floorMod(oldVal.intValue(), LEVEL_TWO_MAX_POS);
                            newPos = Math.floorMod(newVal.intValue(), LEVEL_TWO_MAX_POS);
                        }
                        RocketView rocketToMove = rocketPositionPaneHashMap.get(oldPos).removeRocket();
                        rocketPositionPaneHashMap.get(newPos).addRocketView(rocketToMove);
                    }
                };
                player.playerPositionProperty().addListener(playerPositionListener);
            } else {
                throw new IllegalStateException("Position " + effectivePos + " is not available");
            }
        }
    }

    private void removeFromObservableList(Set<LightPlayerViewModel> players) {
        for (LightPlayerViewModel player : players) {
            int effectivePos;
            if (GameViewModel.getInstance().isTrialProperty().get()) {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), TRIAL_MAX_POS);
            } else {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), LEVEL_TWO_MAX_POS);
            }
            RocketPositionPane rocketPositionPane = rocketPositionPaneHashMap.get(effectivePos);
            if (rocketPositionPane != null) {
                rocketPositionPane.removeRocket();
            }
            player.playerPositionProperty().removeListener(playerPositionListener);
            playersOrderList.remove(player);
        }
    }

    public void activateRocketPositionSelection(){
        for(RocketPositionPane rocketPositionPane : rocketPositionPaneHashMap.values()){
            int ordinal = rocketPositionPane.getOrdinal()+1;
            if(startingPos.containsKey(ordinal)){
                String pos = startingPos.get(ordinal);
                rocketPositionPane.setOnMouseClicked(e->{
                    Request request = new Request();
                    CommandGenerator.getInstance().placeRocketCommand(request, pos);
                    e.consume();
                });
            }
        }
    }

    public void resetRocketPositionSelection(){
        for(RocketPositionPane rocketPositionPane : rocketPositionPaneHashMap.values()){
            rocketPositionPane.setOnMouseClicked(null);
        }
    }
}
