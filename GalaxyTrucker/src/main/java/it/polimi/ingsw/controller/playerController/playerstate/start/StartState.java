package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * The StartState class represents a specific player state within the game's
 * finite state machine where the player can initiate the start of the game.
 * Only a player can "say start" and only once, so the action is synchronized
 */
public class StartState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public StartState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Handles the "Start Game" command by initiating the start of the game if no one
     * has already started it.
     *
     * @param inputCommand the input command received
     */
    private void startGameCommand(InputCommand inputCommand) {
        GameContextBean gameContextBean = game.getGameContextBean();

        //Check if someone has already said start, if not, set the flag to true and send a message to the player
        boolean someoneSaidStart = game.getGameContextBean().getSomeoneSaidStart();
        if (!someoneSaidStart) {
            gameContextBean.setSomeoneSaidStart(true);
            messageBean.setGameContextBean(gameContextBean);

            registerEvent(LogUtils.get(EventType.SAID_START), messageBean);
            sendMessage(null, true);
            handleTurn();
        } else {
            sendErrorMessage("Someone already said start", true);
        }

    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes connections command, early land command and then the S command (Start game command).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.START,
                "",
                "start the game"), this::startGameCommand);
    }

    @Override
    protected void automaticAction() {
    }
}
