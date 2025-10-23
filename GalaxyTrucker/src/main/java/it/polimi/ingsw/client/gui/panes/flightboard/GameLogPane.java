package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.panes.ViewLifeCycle;
import it.polimi.ingsw.client.gui.viewmodel.eventregistry.EventRegistryViewModel;
import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.client.gui.viewmodel.player.PlayerViewModel;
import it.polimi.ingsw.utils.Event;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;


public class GameLogPane extends Pane implements ViewLifeCycle {


    private static final Logger logger = LogManager.getLogger(GameLogPane.class);
    ListView<TextFlow> eventListView;
    ObservableList<Event> model;
    private ListChangeListener<Event> listener;

/*================================CONSTRUCTORS AREA==================================*/
    public GameLogPane() {
        initialize();
        setupBindings();
    }

    private TextFlow formatEvent(Event event) {
        TextFlow textFlow = new TextFlow();
        Text timeStamp = new Text("[" + event.getTimeStamp() + "]");
        timeStamp.getStyleClass().add("time-stamp");
        timeStamp.setFill(Color.GRAY);
        textFlow.getChildren().add(timeStamp);
        if (event.getPlayer() == null) {
            Text text = new Text(event.getText());
            text.getStyleClass().add("game-event-text");
            text.setFill(Color.CYAN);
            textFlow.getChildren().addAll(text);
        } else {

            Text name = new Text(event.getPlayer() + " ");
            name.getStyleClass().add("player-name");
            name.setFill(getPlayerColor(event.getPlayer()));
            Text text = new Text(event.getText());
            text.getStyleClass().add("event-text");
            text.setFill(Color.WHITE);
            textFlow.getChildren().addAll(name, text);
        }
        return textFlow;
    }

    private Color getPlayerColor(String nick) {
        logger.info("Getting color for player " + nick);
        PlayerViewModel viewModel = GameViewModel.getInstance().getPlayerViewModel(nick);
        if (viewModel != null && viewModel.rocketColorProperty().get() != null && viewModel.rocketColorProperty().get().getRocketColor() != null) {
            return switch (viewModel.rocketColorProperty().get().getRocketColor()) {
                case YELLOW -> Color.YELLOW;
                case RED -> Color.RED;
                case BLUE -> Color.BLUE;
                case GREEN -> Color.GREEN;
                default -> Color.PURPLE;
            };
        } else return Color.PURPLE;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void setupBindings() {
        listener = (c) -> {
            ArrayList<Event> added = new ArrayList<>();
            ArrayList<Event> removed = new ArrayList<>();

            while (c.next()) {
                if (c.wasAdded()) added.addAll(c.getAddedSubList());
                if (c.wasRemoved()) removed.addAll(c.getRemoved());
            }
            HashSet<Event> addedHashSet = new HashSet<>(added);
            HashSet<Event> removedHashSet = new HashSet<>(removed);
            HashSet<Event> effectiveAdded = new HashSet<>(addedHashSet);
            HashSet<Event> effectiveRemoved = new HashSet<>(removedHashSet);
            effectiveRemoved.removeAll(addedHashSet);
            effectiveAdded.removeAll(removedHashSet);
            for (Event event : effectiveAdded) {
                eventListView.getItems().add(formatEvent(event));
                eventListView.scrollTo(eventListView.getItems().size() - 1);
            }
            for (Event event : effectiveRemoved) {
                eventListView.getItems().remove(formatEvent(event));
                eventListView.scrollTo(eventListView.getItems().size() - 1);
            }
        };
        model.addListener(listener);
        this.getChildren().add(eventListView);
    }

    @Override
    public void initialize() {
        model = EventRegistryViewModel.getInstance().eventsAscProperty();
        eventListView = new ListView<>();
        eventListView.minWidthProperty().bind(widthProperty());
        eventListView.minHeightProperty().bind(heightProperty());
        eventListView.maxWidthProperty().bind(widthProperty());
        eventListView.maxHeightProperty().bind(heightProperty());

        this.setStyle("""
                -fx-background-color: #1e1e1e;
                -fx-border-color: #404040;
                -fx-border-width: 2px;
                -fx-border-radius: 5px;
                -fx-background-radius: 5px;
                """);

        eventListView.setStyle("""
                -fx-background-color: #252525;
                -fx-control-inner-background: #252525;
                -fx-selection-bar: #404040;
                -fx-selection-bar-non-focused: #303030;
                -fx-border-color: transparent;
                """);
        for (Event event : model) {
            eventListView.getItems().add(formatEvent(event));
        }
        eventListView.scrollTo(eventListView.getItems().size() - 1);
    }

    @Override
    public void dispose() {
        model.removeListener(listener);
    }


}
