package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.concurrent.BrokenBarrierException;

public class RollDiceOneTimeState extends PlayerState {

    public RollDiceOneTimeState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.R,
                "",
                "roll the dice"), this::rollDiceCommand);
    }

    @Override
    protected void automaticAction() {

    }

    private void rollDiceCommand(InputCommand inputCommand) {
        Dice dice = game.getFlightBoard().getDice();
        dice.rollDice();
        messageBean.setFlightBoard(game.getFlightBoard());
        sendMessage("You rolled the dice, the result is: " + dice.toString());
        try {
            gameController.getBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            logger.error(e.getMessage());
        }
    }
}
