package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

/**
 * The StartState class represents a specific player state within the game's
 * finite state machine where the player can initiate the start of the game.
 */
public class StartState extends PlayerState {

    public StartState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.S,
                "",
                "start the game"), this::startGameCommand);
    }

    /**
     * Handles the "Start Game" command by initiating the start of the game if no one
     * has already started it.
     * @param inputCommand the input command received
     */
    private void startGameCommand(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            boolean someoneSaidStart = game.getGameContextBean().getSomeoneSaidStart();
            if (!someoneSaidStart) {
                gameContextBean.setSomeoneSaidStart(true);
                messageBean.setGameContextBean(gameContextBean);
                sendMessage("You said start, game is starting");
                playerFiniteStateMachine.transition(PlayerStateName.WAIT);
                gameController.handleTurn();
            } else {
                sendErrorMessage("Someone already said start");
            }
        }
    }

    @Override
    protected void automaticAction() {
        //nothing to perform
    }
}
