package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

public class DefeatedState extends PlayerState {

    public DefeatedState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.DEFEATED), messageBean);
        sendMessage(null);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    @Override
    protected void initializeCommands() {
        super.initializeCommands();
    }

    @Override
    protected void automaticAction() {

    }
}
