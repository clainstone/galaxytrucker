package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.gui.CommandGenerator;
import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.panes.component.ItemPane;
import it.polimi.ingsw.client.gui.request.Request;
import it.polimi.ingsw.client.gui.viewmodel.board.FlightRouteViewModel;
import it.polimi.ingsw.client.gui.viewmodel.board.LightPlayerViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.model.Player.RocketColor;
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
    private final double ITEM_PANE_DIMENSION = 120.0;
    private final HashMap<Integer, ItemPane> rocketPositionPaneHashMap;
    private final CopyOnWriteArrayList<LightPlayerViewModel> playersOrderList;
    private ListChangeListener<LightPlayerViewModel> playersOrderListListener;
    private ChangeListener<Number> playerPositionListener;
    private HashMap<Integer, String> startingPos = new HashMap<>();

/*================================CONSTRUCTORS AREA==================================*/
    public FlightRoutePane() {
        rocketPositionPaneHashMap = new HashMap<>();
        playersOrderList = new CopyOnWriteArrayList<>();
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            startingPos.put(1, "1");
            startingPos.put(17, "2");
            startingPos.put(16, "3");
            startingPos.put(15, "4");
        } else {
            startingPos.put(1, "1");
            startingPos.put(22, "2");
            startingPos.put(20, "3");
            startingPos.put(19, "4");
        }
        initialize();
        setupBindings();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void activateRocketPositionSelection() {
        for (ItemPane itemPane : rocketPositionPaneHashMap.values()) {
            int ordinal = itemPane.getIndex() + 1;
            if (startingPos.containsKey(ordinal)) {
                String pos = startingPos.get(ordinal);
                itemPane.setOnMouseClicked(e -> {
                    Request request = new Request();
                    CommandGenerator.getInstance().placeRocketCommand(request, pos);
                    e.consume();
                });
            }
        }
    }

    public void resetRocketPositionSelection() {
        for (ItemPane itemPane : rocketPositionPaneHashMap.values()) {
            itemPane.setOnMouseClicked(null);
        }
    }

    private void createPositionPane(RocketPositionPanePosition positionPanePosition) {
        ItemPane itemPane = new ItemPane(positionPanePosition.getOrdinal());
        itemPane.translateXProperty().bind(this.widthProperty().multiply(positionPanePosition.getValue_x()).subtract(itemPane.widthProperty().divide(2)));
        itemPane.translateYProperty().bind(this.heightProperty().multiply(positionPanePosition.getValue_y()).subtract(itemPane.heightProperty().divide(2)));
        rocketPositionPaneHashMap.put(positionPanePosition.getOrdinal(), itemPane);
        if (GameViewModel.getInstance().isTrialProperty().get()) {
            itemPane.minWidthProperty().bind(this.widthProperty().multiply(ITEM_PANE_DIMENSION / 985));
            itemPane.minHeightProperty().bind(this.heightProperty().multiply(ITEM_PANE_DIMENSION / 546));
            itemPane.maxWidthProperty().bind(this.widthProperty().multiply(ITEM_PANE_DIMENSION / 985));
            itemPane.maxHeightProperty().bind(this.heightProperty().multiply(ITEM_PANE_DIMENSION / 546));
        } else {
            itemPane.minWidthProperty().bind(this.widthProperty().multiply(ITEM_PANE_DIMENSION / 1055));
            itemPane.minHeightProperty().bind(this.heightProperty().multiply(ITEM_PANE_DIMENSION / 639));
            itemPane.maxWidthProperty().bind(this.widthProperty().multiply(ITEM_PANE_DIMENSION / 1055));
            itemPane.maxHeightProperty().bind(this.heightProperty().multiply(ITEM_PANE_DIMENSION / 639));
        }
        //rocketPositionPane.setStyle("-fx-border-color: red;fx-border-width: 8px;fx-border-style: solid;");
        this.getChildren().add(itemPane);
    }

    private void addToObservableList(Set<LightPlayerViewModel> players) {
        for (LightPlayerViewModel player : players) {
            int effectivePos;
            if (GameViewModel.getInstance().isTrialProperty().get()) {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), TRIAL_MAX_POS);
            } else {
                effectivePos = Math.floorMod(player.playerPositionProperty().get(), LEVEL_TWO_MAX_POS);
            }
            ItemPane rocketPositionPane = rocketPositionPaneHashMap.get(effectivePos);
            if (rocketPositionPane != null) {
                RocketColor color = LocalModel.getInstance().getGame().getPlayerByNickname(player.playerNameProperty().get()).getRocketColor();
                if (color != null) {
                    rocketPositionPane.replacePane(color);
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
                        rocketPositionPaneHashMap.get(oldPos).clear();
                        rocketPositionPaneHashMap.get(newPos).replacePane(color);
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
            ItemPane rocketPositionPane = rocketPositionPaneHashMap.get(effectivePos);
            if (rocketPositionPane != null) {
                rocketPositionPane.clear();
            }
            player.playerPositionProperty().removeListener(playerPositionListener);
            playersOrderList.remove(player);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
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
        playersOrderListListener = (c) -> {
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
}
