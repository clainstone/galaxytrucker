package it.polimi.ingsw.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the first state that is assigned to PlayerFiniteStateMachine
 */
@JsonIgnoreProperties(value = {"game", "playerFiniteStateMachine", "modelStateBean"})
public class StartPlayerState implements PlayerState {

    private Game game;
    private String name;
    private Map<String, Command> commandMap;
    private PlayerFiniteStateMachine playerFiniteStateMachine;
    private ModelStateBean modelStateBean;


    //LAMBDAS AREA


    private final Command startCommand = (message) -> {
        modelStateBean = new ModelStateBean(game, playerFiniteStateMachine.getPlayer());
        modelStateBean.setPrompt("The game has started");
        try {
            modelStateBean.serialize();
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    };
    private final Command otherCommand = (message)->{
        return 1;
    };

    public StartPlayerState() {
    }

    /**
     * Class constructor
     *
     * @param game                     reference to current game
     * @param playerFiniteStateMachine reference to playerFiniteStateMachine
     */
    public StartPlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        this.game = game;
        name = "START_STATE";
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        commandMap = new HashMap<>();
        commandMap.put("START", startCommand);
        commandMap.put("OTHER", otherCommand);
    }


    @Override
    public void enter() {

    }

    @Override
    public void acceptMessage(InputMessage message) {
        int statusCode;
        statusCode = commandMap.get(message.getCommand()).execute(message);
        if (statusCode == 0) {
            ChoosingRocketState chooseRocketState = new ChoosingRocketState(game, playerFiniteStateMachine);
            playerFiniteStateMachine.setCurrentState(chooseRocketState);
            exit();
            chooseRocketState.enter();
            //eventuale logica da parte del amministratore per eseguire azioni
        } else {
            throw new IllegalStateException("ERROR: Game cannot be created");
        }

    }

    @Override
    public void exit() {
        try {
            modelStateBean.serialize();
            modelStateBean.sendMessage();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getName() {
        return name;
    }
}
