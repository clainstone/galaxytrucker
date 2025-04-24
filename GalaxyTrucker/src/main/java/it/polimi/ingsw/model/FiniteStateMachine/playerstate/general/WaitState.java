package it.polimi.ingsw.model.FiniteStateMachine.playerstate.general;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class WaitState extends PlayerState {

    public WaitState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine){
        super(game, playerFiniteStateMachine);
        setName("WAIT_STATE");
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        messageBean.setPrompt("Wait for other players moves");
        clearCommandMap();



    }
}
