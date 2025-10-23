package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

/**
 * Represents the state of a player in the Galaxy Trucker game when they have
 * finished building their ship (or the timer has forced them to stop) and are
 * now required to place their rocket on the flight board to determine their
 * starting position for the flight phase.
 */
public class PlacingRocketState extends PlayerState {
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
    public PlacingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes already present commands of connection,early land command and PR command.
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.PR,
                "<index>",
                "place your rocket"), this::PlaceRocketCommand);

    }


    /**
     * tries to set the rocket position to the first available place.
     * once the place is found a message is sent to the player, and there's a transition to the CheckShip state
     */
    @Override
    protected void automaticAction() {
        longWait();

        int max = game.getActivePlayerListSize();
        int i = 1;

        //Places the rocket in the first free position in the flight route
        while (i <= max) {
            try {

                //Try to set the starting position of the player as i
                game.getFlightBoard().setStartingPos(getPlayer(), i);
                break;
            } catch (InvalidIndexException e) {
                throw new RuntimeException(e);
            } catch (AlreadyTakenPositionException e) {
                //If that position is already taken, try the next one
                i++;
            }
        }

        messageBean.setFlightBoard(game.getFlightBoard());
        registerEvent(LogUtils.get(EventType.PLACE_ROCKET, i), messageBean);
        sendMessage(null, true);
        playerFiniteStateMachine.transition(PlayerStateName.CHECK_SHIP);
    }
}
