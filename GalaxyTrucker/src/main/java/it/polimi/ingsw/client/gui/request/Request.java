package it.polimi.ingsw.client.gui.request;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableObjectValue;

import java.time.LocalDateTime;

/**
 * Represents a request containing various properties such as a message ID, status code,
 * timestamp, and assigned state.
 */
public class Request {
    private Integer messageID;
    private ObjectProperty<StatusCode> statusCodeProperty;
    private LocalDateTime timeStamp;
    private ObjectProperty<PlayerStateName> stateAssignedProperty;

/*================================CONSTRUCTORS AREA==================================*/
    public Request() {
        timeStamp = LocalDateTime.now();
        statusCodeProperty = new SimpleObjectProperty<>();
        stateAssignedProperty = new SimpleObjectProperty<>();
    }

/*================================GETTERS AREA==================================*/
    public Integer getMessageID() {
        return messageID;
    }

    public ObservableObjectValue<StatusCode> getStatusCodeProperty() {
        return statusCodeProperty;
    }

    public ObjectProperty<PlayerStateName> getStateAssignedProperty() {
        return stateAssignedProperty;
    }

//*================================SETTERS AREA==================================*/
    public void setStatusCodeProperty(StatusCode statusCode) {
        this.statusCodeProperty.set(statusCode);
    }

    public void setStateAssignedProperty(PlayerStateName stateAssigned) {
        this.stateAssignedProperty.set(stateAssigned);
    }

    public void setId(int id) {
        this.messageID = id;
    }
}
