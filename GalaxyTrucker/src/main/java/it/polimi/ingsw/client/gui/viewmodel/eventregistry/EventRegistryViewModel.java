package it.polimi.ingsw.client.gui.viewmodel.eventregistry;

import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class EventRegistryViewModel {

    private static EventRegistryViewModel instance;

    private final ListProperty<Event> eventsAsc = new SimpleListProperty<>(FXCollections.observableArrayList());


/*================================CONSTRUCTORS AREA==================================*/
    private EventRegistryViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void reset() {
        eventsAsc.clear();
        instance = null;
    }

    public ListProperty<Event> eventsAscProperty() {
        return eventsAsc;
    }

    public void updateFromModel(EventRegistry model) {
        if (model != null) updateObservableList(eventsAsc, model.getEvents());
    }

    public void addEvent(Event event) {
        eventsAsc.get().add(event);
    }

/*================================GETTERS AREA==================================*/
    public static EventRegistryViewModel getInstance() {
        if (instance == null) {
            instance = new EventRegistryViewModel();
        }
        return instance;
    }

    private <Event> void updateObservableList(ObservableList<Event> observableList, ArrayList<Event> modelList) {
        if (modelList != null) {
            observableList.setAll(modelList);
        } else {
            observableList.clear();
        }
    }

}