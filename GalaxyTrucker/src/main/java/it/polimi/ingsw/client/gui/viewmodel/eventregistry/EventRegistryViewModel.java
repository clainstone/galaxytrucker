package it.polimi.ingsw.client.gui.viewmodel.eventregistry;

import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.utils.EventRegistry;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;

public class EventRegistryViewModel  {

    private static EventRegistryViewModel instance;

    private  final ListProperty<Event> eventsAsc = new SimpleListProperty<>(FXCollections.observableArrayList());
    private  final ListProperty<Event> lastEvents = new SimpleListProperty<>(FXCollections.observableArrayList());


    private EventRegistryViewModel() {}

    public EventRegistryViewModel getInstance(){
        if(instance == null){
            instance = new EventRegistryViewModel();
        }
        return instance;
    }

    public  ListProperty<Event> eventsAscProperty() {
        return eventsAsc;
    }

    public  ListProperty<Event> lastEventsProperty() {
        return lastEvents;
    }


    public  void updateFromModel(EventRegistry model) {
        updateObservableList(eventsAsc, model.getEvents());
        updateObservableList(lastEvents, model.getLastEvents(5)); // Adjust limit as needed
    }

    public  void addEvent(Event event) {
        eventsAsc.get().add(event);
        lastEvents.get().addFirst(event);
    }

    private   <T> void updateObservableList(ObservableList<T> observableList, ArrayList<T> modelList) {
        if (modelList != null) {
            observableList.setAll(modelList);
        } else {
            observableList.clear();
        }
    }

}