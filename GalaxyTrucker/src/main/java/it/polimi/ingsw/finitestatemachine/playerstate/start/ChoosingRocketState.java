package it.polimi.ingsw.finitestatemachine.playerstate.start;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;

import java.util.HashMap;
import java.util.Map;

public class ChoosingRocketState implements PlayerState {
    private Game game;
    private String name;
    private Map<String, Command> commandMap;
    private PlayerFiniteStateMachine playerFiniteStateMachine;
    private ModelStateBean modelStateBean;
    private MessageBean messageBean;

    private final Command chooseRocketCommand = (message) ->{

        return 0;
    };


   public ChoosingRocketState() {}


    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        this.game = game;
        name = "CHOOSING_ROCKET";
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        commandMap = new HashMap<>();
        commandMap.put("CHOOSE", chooseRocketCommand);
    }

    @Override
    public void enter() {
       MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer(), game);
       messageBean.setPrompt("From now you can choose a rocket");
    }

    @Override
    public void exit() {

    }

    @Override
    public void acceptMessage(InputMessage message) {

    }

    @Override
    public String getName() {
        return "";
    }
}
