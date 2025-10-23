package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Represent a state in which a player can accept or decline a reward in the game.
 */
public class AcceptingRewardState extends PlayerState {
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
     *                                 to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     */
    public AcceptingRewardState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        getPlayer().setAcceptedReward(false);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Processes the player's command to accept or decline a reward in the game.
     * The method validates the command's attributes and updates the player's status
     * accordingly.
     *
     * @param inputCommand an InputCommand object containing the player's input
     */
    private void acceptRewardCommand(InputCommand inputCommand) {
        Player mementoPlayer = getPlayer().clone();
        try {
            //0
            String attribute = inputCommand.getAttributesList().getFirst();

            if (attribute.equals("yes")) {
                getPlayer().setAcceptedReward(true);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.GENERIC, "has accepted the reward"), messageBean);
                sendMessage(null, true);
                handleTurn();
            } else if (attribute.equals("no")) {
                getPlayer().setAcceptedReward(false);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.GENERIC, "hasn't accepted the reward"), messageBean);
                sendMessage(null, true);
                handleTurn();
            } else {
                game.setPlayer(mementoPlayer);
                sendErrorMessage("Invalid attributes", false);
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(mementoPlayer);
            sendErrorMessage("Invalid attribute", false);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands, the early land command and the CH command (acceotRewardCinnabd)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHOOSE, "<choose>(yes|no)", "decide to accept the reward"), this::acceptRewardCommand);
    }

    /**
     * a message of reward rejected is sent to the player, the player's state is updated to the wait State.
     */
    @Override
    protected void automaticAction() {

        longWait();
        //The player decided to not accept the reward
        getPlayer().setAcceptedReward(false);
        messageBean.setPlayer(getPlayer());
        registerEvent(LogUtils.get(EventType.GENERIC, "hasn't accepted the reward"), messageBean);
        sendMessage(null, true);
        handleTurn();
    }


}
