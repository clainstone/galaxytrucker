package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * Represents the state of a player in which the player is tasked with removing a specified number of batteries.
 * This can happen every time that the player doesn't own necessary goods to remove from the ship
 */
public class RemovingBatteriesState extends PlayerState {


/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public RemovingBatteriesState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Handles the removal of a battery from the player's ship based on the provided input command.
     *
     * @param inputCommand the command containing the attributes for x and y coordinates where the battery
     *                     should be removed.
     */
    private void removeBatteryCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            getPlayer().getShip().removeBatteryAt(new Coordinates(x, y));
            getPlayer().decreaseBatteryToBeRemoved();
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVE_BATTERY, xExt, yExt), messageBean);
            if (getPlayer().getBatteryToBeRemoved() == 0) {
                registerEvent(LogUtils.get(EventType.STOP, "removing batteries"), messageBean);
                sendMessage(null, true);
                handleTurn();
            } else if (getPlayer().getBatteryToBeRemoved() < 0) {
                logger.error("Batteries cannot be negative");
            } else {
                sendMessage(null, false);
            }
        } catch (InvalidIndexException | EmptyCoordinatesException | NoSuchElementException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes default commands in PlayerState and adds RM command (remove Battery command)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove battery"), this::removeBatteryCommand);
    }

    /**
     * The system automatically decides that the disconnected player's batteries have to be removed.
     * Happens only if the player is disconnected or crash.
     * the Player's state is then set to WaitState.
     */
    @Override
    protected void automaticAction() {
        //Removes random batteries from the ship.
        ArrayList<Coordinates> batteryRemoved = getPlayer().getShip().removeBatteries(getPlayer().getBatteryToBeRemoved());

        for (Coordinates coordinates : batteryRemoved) {
            registerEvent(LogUtils.get(EventType.REMOVE_BATTERY, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean);
        }

        registerEvent(LogUtils.get(EventType.STOP, "removing batteries"), messageBean);

        messageBean.setPlayer(getPlayer());
        sendMessage(null, true);
        handleTurn();
    }
}
