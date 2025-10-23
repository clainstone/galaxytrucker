package it.polimi.ingsw.controller.playerController.playerstate.cards;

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
 * this class represents the State where the player has to roll the dice.
 * the class only handles the right execution of this task.
 */
public class RollDiceOneTimeState extends PlayerState {

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public RollDiceOneTimeState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * this method roll the dice then send the message of the result.
     * it then sets the player's state to Wait state.
     *
     * @param inputCommand the input command to roll the dice
     */
    private void rollDiceCommand(InputCommand inputCommand) {
        game.getFlightBoard().rollDice();
        messageBean.setFlightBoard(game.getFlightBoard());
        registerEvent(LogUtils.get(EventType.ROLL_DICE, game.getFlightBoard().getDiceValue()), messageBean);
        sendMessage(null, true);
        handleTurn();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the PlayerState's default command, it also adds the R command (rollDiceCommand)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.ROLL,
                "",
                "roll the dice"), this::rollDiceCommand);
    }

    /**
     * if the player disconnects or crashes the state automatically roll the dice for him.
     */
    @Override
    protected void automaticAction() {
        //If this player is the leader and need to roll the dice, he can do it. Otherwise, the game could
        //have remained blocked in this state.
        longWait();
        rollDiceCommand(null);
    }
}
