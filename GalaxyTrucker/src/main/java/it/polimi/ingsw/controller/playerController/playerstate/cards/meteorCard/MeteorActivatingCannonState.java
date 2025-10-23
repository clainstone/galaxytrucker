package it.polimi.ingsw.controller.playerController.playerstate.cards.meteorCard;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * This state allows the player to activate their cannons to protect against incoming meteors
 * or stop the activation process and evaluate the effects of cannon performance.
 */
public class MeteorActivatingCannonState extends PlayerState {
    private final Direction shotDirection;
    private final int shotCoordinate;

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
    public MeteorActivatingCannonState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        shotCoordinate = getPlayer().getShotsCoordinate();
        shotDirection = getPlayer().getShotsDirection();
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Stops the activation process of the cannons by determining if a shot has hit a target
     * if the ship is protected by active cannons.
     *
     * @param inputCommand the command received.
     */
    private void stopActivatingCannonsCommand(InputCommand inputCommand) {
        try {

            //Gets the protected coordinate by cannons given the direction of the meteor
            ArrayList<Integer> protectedCoordinates = getPlayer().getShip().calcCannonProtectedCoordinates(shotDirection);

            //Gets the coordinate of the component that could be hit.
            Coordinates coordinates = getPlayer().getShip().isHitShot(shotDirection, shotCoordinate);
            if (coordinates != null) {
                //OK
                ShipComponent shipComponent = getPlayer().getShip().getComponentAt(coordinates);
                if (protectedCoordinates.contains(shotCoordinate)) {
                    //Cannon worked correctly and destroyed the meteor.
                    messageBean.setPlayer(getPlayer());
                    registerEvent(LogUtils.get(EventType.SURVIVED_TO_SHOT, "that side was protected by a cannon"), messageBean);
                    sendMessage(null, true);
                    handleTurn();
                } else {
                    //KO
                    removeDestroyedComponents(shotDirection, shotCoordinate, coordinates, "big meteor");

                    if (getPlayer().getShip().checkFragmentation()) {
                        //Ship has been fragmented
                        sendMessage(null, true);
                        playerFiniteStateMachine.transition(PlayerStateName.FLYING_SHIP_FIX);
                    } else {
                        messageBean.setPlayer(getPlayer());
                        sendMessage(null, true);
                        handleTurn();
                    }
                }
            } else {
                logger.error("Invalid behaviour");
                throw new RuntimeException();
            }
        } catch (InvalidIndexException | EmptyCoordinatesException | SolderedComponentException e) {
            logger.error("This should not happen");
            throw new RuntimeException();
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands, early land command, the AC command and the ST command are then added
     * (activate command and stop activating command)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xCannon> <yCannon> <xBattery> <yBattery>",
                "activate cannon"), this::activateCannonCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP,
                "",
                "stop activating"), this::stopActivatingCannonsCommand);
    }

    /**
     * executes the StopActivating command after a delay of 2 seconds
     */
    @Override
    protected void automaticAction() {
        longWait();

        //Does nothing
        stopActivatingCannonsCommand(null);
    }
}
