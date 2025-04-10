package it.polimi.ingsw.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Game.GameState;

import java.util.Map;

public class ModelStateMessage extends Message {
    private Game game;
    private Map<String, OutPutMessage> playersPrompts;
    /**
     * No-args constructor
     */
    public ModelStateMessage() {}


    /**
     * Retrives the game status encapsulated in this message, this is generated every time a players modify the model
     * @return the reference to the current game
     */
    public Game getGameState() {
        return game;
    }

    /**
     * Sets the game for this message
     * @param game the Game containing a new status to be set
     */
    public void setGameState(Game game) {
        this.game = game;
    }

    public String serialize() throws JsonMappingException, JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.registerModule(new Jdk8Module()).writeValueAsString(this);
    }
}
