package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;

/**
 * The StartState class represents a specific player state within the game's
 * finite state machine where the player can initiate the start of the game.
 */
public class StartState extends PlayerState {

    public StartState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    /**
     * Handles the "Start Game" command by initiating the start of the game if no one
     * has already started it.
     * @param inputCommand the input command received
     */
    private void StartGameCommand(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            Boolean someoneSaidStart = game.getGameContextBean().getSomeoneSaidStart();
            if (!someoneSaidStart) {
                send(messageBean);
                gameContextBean.setSomeoneSaidStart(true);
                gameController.handleTurn();
            } else {
                messageBean.setPrompt("Someone already said 'Start'");
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                send(messageBean);
            }
        }
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.S,
                "",
                new ArrayList<>(),
                "start the game"), this::StartGameCommand);
    }

    @Override
    protected void automaticAction() {
        //nothing to perform
    }
}
