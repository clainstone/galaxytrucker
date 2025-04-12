package it.polimi.ingsw.messages;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.model.components.*;

import java.util.List;
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InputMessage.class, name = "INPUT_MESSAGE"),
        @JsonSubTypes.Type(value = ModelStateMessage.class, name = "MODEL_STATE_MESSAGE"),
        @JsonSubTypes.Type(value = OutPutMessage.class, name = "OUTPUT_STATE_MESSAGE"), //deprecated
        @JsonSubTypes.Type(value = MessageBean.class, name = "MESSAGE_BEAN"),
        @JsonSubTypes.Type(value = MessageWrapper.class, name = "MESSAGE_WRAPPER"),

})
abstract public class Message {
    private String type;
    private String sender;

    /**
     * Void constructor used by Jackson framework
     */
    public Message() {}

    /**
     * Constructs a Message instance with the specified type and sender.
     * @param type the type of the message
     * @param sender the sender of the message
     */
    public Message(String type, String sender) {
        this.type = type;
        this.sender = sender;
    }

    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getSender() {
        return sender;
    }
    
    public void setSender(String sender) {
        this.sender = sender;
    }


}
