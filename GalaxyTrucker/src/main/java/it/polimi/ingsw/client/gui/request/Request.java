package it.polimi.ingsw.client.gui.request;

import it.polimi.ingsw.beans.StatusCode;
import javafx.beans.value.ObservableObjectValue;

import java.time.LocalDateTime;

public class Request {

    private Integer messageID;
    private ObservableObjectValue<StatusCode> statusCodeProperty;
    private LocalDateTime timeStamp;

    public Request(Integer messageID) {
        this.messageID = messageID;
        timeStamp = LocalDateTime.now();
    }


    public Integer getMessageID() {
        return messageID;
    }

    public ObservableObjectValue<StatusCode> getStatusCodeProperty() {
        return statusCodeProperty;
    }
    public void setStatusCodeProperty(ObservableObjectValue<StatusCode> statusCodeProperty) {
        this.statusCodeProperty = statusCodeProperty;
    }

    public void setId(int id){
        this.messageID = id;
    }


}
