package it.polimi.ingsw.messages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;



/**
 * A wrapper that encapsulate serialized messages of <code>MessageBean</code> objects obtained using his <code>serialize()</code>
 * method. These objects are serialized as string to travel in the network
 */

public class MessageWrapper extends Message {
    String jsonMessage;

    /**
     * Empty class constructor.
     */
    public MessageWrapper() {}


    public MessageWrapper(String jsonMessage, Integer messageId) {
        super("MESSAGE_WRAPPER", "SERVER", messageId);
        this.jsonMessage = jsonMessage;
    }

    /**
     * Retrieves the serialized string of <code>MessageBean</code> objects.
     */
    public String getJsonMessage() {
        return jsonMessage;
    }

    /**
     * Serialize this message as a Json string and return it to the caller. This is used in network module
     * @return serialized json string
     * @throws JsonProcessingException if serialization didn't end well.
     */
    public String serialize() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.registerModule(new Jdk8Module()).writeValueAsString(this);
    }
}
