package it.polimi.ingsw.controller.playerController.playerstate.cards;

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
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * Represents the state of a player when activating shields in the game.
 */
public class ActivatingShields extends PlayerState {
    private static final Logger logger = LogManager.getLogger(ActivatingShields.class);
    private final int shotCoordinate;
    private final Direction shotDirection;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online and sets the ShotsCoordinate and the ShotDirection.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public ActivatingShields(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        shotCoordinate = getPlayer().getShotsCoordinate();
        shotDirection = getPlayer().getShotsDirection();
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Activates the shields of the player's ship using specified battery coordinates.
     * This method processes the input command to extract and convert coordinate information
     * and then performs the shield activation.
     *
     * @param inputCommand the input command containing the attributes
     */
    private void activatingShieldsCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {

            //0
            int xShieldExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int xShield = xConverter(xShieldExt);

            //1
            int yShieldExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int yShield = yConverter(yShieldExt);

            //2
            int xBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int xBattery = xConverter(xBatteryExt);

            //3
            int yBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
            int yBattery = yConverter(yBatteryExt);

            getPlayer().getShip().activateShield(new Coordinates(xShield, yShield), new Coordinates(xBattery, yBattery));

            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.ACTIVATE_SHIELD, xShieldExt, yShieldExt, xBatteryExt, yBatteryExt), messageBean);
            sendMessage(null, false);
        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        }

    }

    /**
     * Stops the activation of the player's ship shields.
     * This method processes the player's current shield-protected directions to determine
     * if an incoming shot direction is blocked or results in damage to the ship. It registers
     * events for shield usage, missed shots, component destruction, and possible ship fragmentation.
     *
     * @param inputCommand
     */
    private void stopActivatingShieldsCommand(InputCommand inputCommand) {
        registerEvent(LogUtils.get(EventType.STOP, "activating shields"), messageBean);
        ArrayList<Direction> protectedDirections = getPlayer().getShip().calcShieldProtectedDirection();
        if (protectedDirections.contains(shotDirection)) {
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.SURVIVED_TO_SHOT, "that side was protected by a shield"), messageBean);
            sendMessage(null, true);
            handleTurn();
        } else {
            //The component got destroyed
            //Gets the coordinate of the component to be removed, this is also called in the turn handler
            Coordinates coordinates = getPlayer().getShip().isHitShot(shotDirection, shotCoordinate);
            if (coordinates != null) {
                try {

                    removeDestroyedComponents(shotDirection, shotCoordinate, coordinates, "shot");
                    messageBean.setPlayer(getPlayer());
                    sendMessage(null, true);
                    if (getPlayer().getShip().checkFragmentation()) {
                        //The ship has been fragmented
                        playerFiniteStateMachine.transition(PlayerStateName.FLYING_SHIP_FIX);
                    } else {
                        handleTurn();
                    }
                } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
                    logger.error("Invalid behaviour");
                }
            } else {
                logger.error("Coordinates cannot be null");
            }

        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands, the early land command and the AS command (Activate Shild) and the ST command (stop activating command).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xShield> <yShield> <xBattery> <yBattery>",
                "activate shield"), this::activatingShieldsCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP,
                "",
                "stop activating"), this::stopActivatingShieldsCommand);
    }

    /**
     * Executes StopActivating command after a delay of 2 seconds.
     * it Happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        stopActivatingShieldsCommand(null);
    }

}
