package it.polimi.ingsw.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.ModelStateMessage;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the first state that is assigned to PlayerFiniteStateMachine
 */
@JsonIgnoreProperties(value = {"game", "playerFiniteStateMachine", "modelStateMessage" })
public class StartPlayerState implements PlayerState {

    private Game game;
    private String name;
    private Map<String, Command> commandMap;
    private PlayerFiniteStateMachine playerFiniteStateMachine;
    private ModelStateMessage modelStateMessage;

    // FUNCTIONAL INTERFACE
    private final Command startCommand = (message) -> {
        //fa cose
        boolean bool = true; //server solo per questo esempio per distinguere i due casi in cui (return code = 0 / return code = 1)
        modelStateMessage = new ModelStateMessage(game);
        if (bool) {
            modelStateMessage.registerAll("Il model del gioco é stato creato!");
            System.out.println("Il model del gioco é stato creato!" + "\n"); //debugging
            //esiste anche la chiamata register(player)
            return 0;
        } else {
            modelStateMessage.registerAll("Non andato a buon fine, non verrá eseguita la transizione al prossimo stato");
            //esiste anche la chiamata register(player)
            return 1;
        }
    };

    public StartPlayerState() {
    }

    /**
     * Class constructor
     * @param game reference to current game
     * @param playerFiniteStateMachine reference to playerFiniteStateMachine
     */
    public StartPlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        this.game = game;
        name = "START_STATE";
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        commandMap = new HashMap<>();
        commandMap.put("START", startCommand);
    }


    @Override
    public void enter() {

    }

    @Override
    public void acceptMessage(InputMessage message) {
        //gli status code possono essere utilizzati per selezionare gli stati futuri
        int statusCode = 0;
        statusCode = commandMap.get(message.getCommand()).execute(message);
        if (statusCode == 0)
            playerFiniteStateMachine.transition(new ChoosingRocketState(), modelStateMessage);
    }

    @Override
    public void exit() {

    }

    @Override
    public String getName() {
        return name;
    }
}
