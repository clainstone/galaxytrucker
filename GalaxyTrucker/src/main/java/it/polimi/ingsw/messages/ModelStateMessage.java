package it.polimi.ingsw.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
//con serialize fa uno snapshot del game e lo memorizza nella string gameState -> il messaggio viene messo nella coda -> il messaggio é
//a sua volta serializzato in json dalla network una volta che lo ha preso dalla coda

/**
 * This class is used to contains model's state and player outputs to be displayed in the view
 */
public class ModelStateMessage extends Message {
    private Game game;
    private String gameState;
    private Map<String, OutPutMessage> playersPrompts;
    private String modelStateString;

    /**
     * No-args constructor
     */
    public ModelStateMessage() {
    }

    public ModelStateMessage(Game game) {
        this.game = game;
        playersPrompts = new HashMap<>();
    }

    /**
     * Retrieves the game status encapsulated in this message, this is generated every time a players modify the model
     *
     * @return the reference to the current game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Sets the game for this message
     *
     * @param game the Game containing a new status to be set
     */
    public void setGame(Game game) {
        this.game = game;
    }


    /**
     * Gets the json string containing game state
     *
     * @return the reference to game state json string
     */
    public String getGameState() {
        return gameState;
    }

    /**
     * Serializes the current game object into its JSON representation.
     *
     * @throws JsonMappingException    if there is an issue with mapping the game object to JSON
     * @throws JsonProcessingException if there is an issue with processing the JSON
     */
    public void serialize() throws JsonMappingException, JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        modelStateString = mapper.registerModule(new Jdk8Module()).writeValueAsString(game);
        System.out.println(modelStateString); //debug
    }

    public Map<String, OutPutMessage> getPlayersPrompts() {
        return playersPrompts;
    }

    public void setPlayersPrompts(Map<String, OutPutMessage> playersPrompts) {
        this.playersPrompts = playersPrompts;
    }

    /**
     * Sets the prompt string to all online players in playerPrompts map;
     *
     * @param prompt the prompt to be set
     */
    public void registerAll(String prompt) {
        for (Player player : game.getPlayerList()) {
            if (player.isOnline()) {
                playersPrompts.put(player.getNickname(), new OutPutMessage("PROMPT", "SERVER", prompt, player.getNickname()));
            }
        }
    }

    /**
     * Sets the prompt string in playerPrompts only to the given player;
     *
     * @param prompt the prompt to be set
     * @param player the player which to set the prompt
     */
    public void register(String prompt, Player player) {
        if (player.isOnline()) {
            playersPrompts.put(player.getNickname(), new OutPutMessage("PROMPT", "SERVER", prompt, player.getNickname()));
        } else throw new NoSuchElementException("ERROR, THIS IS A BUG : Player is not online");
    }

    /**
     * Send the message to players name specified in the message
     */
    public void sendMessage() {
        game.sendMessage(this);
    }
}
