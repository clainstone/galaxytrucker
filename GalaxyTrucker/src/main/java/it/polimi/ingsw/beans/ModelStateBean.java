package it.polimi.ingsw.beans;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
//con serialize fa uno snapshot del game e lo memorizza nella string gameState -> il messaggio viene messo nella coda -> il messaggio é
//a sua volta serializzato in json dalla network una volta che lo ha preso dalla coda

/**
 * A helper class to make serialization and sending of messages easier
 */
@JsonIgnoreProperties(value = {"serializedString", "receiver"})
public class ModelStateBean{
    private Game game;
    private String prompt;
    private String serializedString;
    private Player receiver;

    /**
     * No-args constructor
     */
    public ModelStateBean() {
    }

    public ModelStateBean(Game game, Player receiver) {
        this.game = game;
        this.receiver = receiver;
    }

    /**
     * Retrieves the game status encapsulated in this message, this is generated every time a players modify the model
     *
     * @return the reference to the current game
     */
    public Game getGame() {
        return game;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public Player getReceiver() {
        return receiver;
    }

    public void setReceiver(Player receiver) {
        this.receiver = receiver;
    }

    public String getSerializedString() {
        return serializedString;
    }

    public void setSerializedString(String serializedString) {
        this.serializedString = serializedString;
    }
    /**
     * Serializes the current game object into its JSON representation, like a screenshot of the authoritative status of the
     * game in the server
     * @throws JsonMappingException    if there is an issue with mapping the game object to JSON
     * @throws JsonProcessingException if there is an issue with processing the JSON
     */
    public void serialize() throws JsonMappingException, JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        serializedString = mapper.registerModule(new Jdk8Module()).writeValueAsString(this);
        //System.out.println(modelStateString); //debug
    }
    /**
     * Sends the message to players name specified in the message
     */
    public void sendMessage() {
        MessageWrapper messageWrapper = new MessageWrapper(serializedString, receiver.getNickname());
        game.sendMessage(messageWrapper);
    }

}
