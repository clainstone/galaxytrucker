package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;

import java.util.concurrent.BrokenBarrierException;

public class RollDiceOneTimeState extends PlayerState {

    public RollDiceOneTimeState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.R,
                "",
                "roll the dice"), this::rollDiceCommand);
    }

    @Override
    protected void automaticAction() {
        //If this player is the leader and need to roll the dice, he can do it. Otherwise, the game could
        //have remained blocked in this state.
        longWait();
        rollDiceCommand(null);
    }

    private void rollDiceCommand(InputCommand inputCommand) {
        game.getFlightBoard().rollDice();
        messageBean.setFlightBoard(game.getFlightBoard());
        registerEvent(LogUtils.get(EventType.ROLL_DICE, game.getFlightBoard().getDiceValue()), messageBean);
        messageBean.setPromptForAll(true);
        sendMessage(getPlayer().getNickname() + " " + LogUtils.get(EventType.ROLL_DICE, game.getFlightBoard().getDiceValue()));
        try {
            playerFiniteStateMachine.transition(PlayerStateName.WAIT);
            gameController.getBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            logger.error(e.getMessage());
        }
    }
}
