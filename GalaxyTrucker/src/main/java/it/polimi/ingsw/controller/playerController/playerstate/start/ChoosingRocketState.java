package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.*;

/**
 * Represents the state in which a player selects their rocket's color. This state
 * handles the player's input for choosing a rocket, validates the selection
 */
public class ChoosingRocketState extends PlayerState {

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.CH,
                "<color>(yellow|red|blue|green)",
                "choose the color of your rocket"), this::ChooseRocketCommand);
    }

    @Override
    protected void automaticAction() {
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            RocketColor rocketColor = gameContextBean.getRemainingRocketColor().removeFirst();
            messageBean.setGameContextBean(gameContextBean);
            Player player = getPlayer();
            player.setRocketColor(rocketColor);
            messageBean.setPlayer(player);
        }
        send(messageBean);
        gameController.handleTurn();
    }

    /**
     * Handles the player's rocket selection process by validating the input color
     * and assigning it to the player if available. Provides appropriate feedback
     * messages depending on the success or failure of the operation.
     * @param inputCommand the command object containing details about the player's
     *                     input, including the rocket color
     */
    private void ChooseRocketCommand(InputCommand inputCommand) {
        RocketColor rocketColor = null;
        try {

            //TOKEN 0
            rocketColor = RocketColor.valueOf(inputCommand.getAttributesList().get(0));
        } catch (IllegalArgumentException e) {
            messageBean.setPrompt("This rocket color does not exist, try again");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
            return;
        }
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                messageBean.setGameContextBean(gameContextBean);
                Player player = getPlayer();
                player.setRocketColor(rocketColor);
                messageBean.setPlayer(player);
                messageBean.setStatusCode(StatusCode.OK);
                send(messageBean);
            } else {
                messageBean.setPrompt("This rocket has already been taken, try again");
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                send(messageBean);
                return;
            }
            gameController.handleTurn();
        }

    }
}


