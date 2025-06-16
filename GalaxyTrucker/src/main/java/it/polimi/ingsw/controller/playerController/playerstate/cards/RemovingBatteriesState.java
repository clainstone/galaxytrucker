package it.polimi.ingsw.controller.playerController.playerstate.cards;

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
import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;

import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * Represents the state of a player in which the player is tasked with removing a specified number of batteries.
 * This can happen every time that the player doesn't own necessary goods to remove from the ship
 */
public class RemovingBatteriesState extends PlayerState {

    private int batteriesToRemove;

    public RemovingBatteriesState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        this.batteriesToRemove = getPlayer().getBatteryToBeRemoved();
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove battery"), this::removeBatteryCommand);
    }

    @Override
    protected void automaticAction() {
        //Removes random batteries from the ship.
       ArrayList<Coordinates> batteryRemoved = getPlayer().getShip().removeBatteries(batteriesToRemove);

       for(Coordinates coordinates : batteryRemoved){
           registerEvent(LogUtils.get(EventType.REMOVE_BATTERY, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean);
       }

       registerEvent(LogUtils.get(EventType.STOP, "removing batteries"), messageBean);

       messageBean.setPlayer(getPlayer());
       sendMessage(null);
       handleTurn();
    }

    /**
     * Handles the removal of a battery from the player's ship based on the provided input command.
     *
     * @param inputCommand the command containing the attributes for x and y coordinates where the battery
     *                     should be removed.
     */
    private void removeBatteryCommand(InputCommand inputCommand){
        Player memento = getPlayer().clone();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            getPlayer().getShip().removeBatteryAt(new Coordinates(x,y));
            getPlayer().decreaseBatteryToBeRemoved();
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVE_BATTERY, xExt, yExt), messageBean);
            if(batteriesToRemove == 0){
                registerEvent(LogUtils.get(EventType.STOP, "removing batteries"), messageBean);
                sendMessage("You " + LogUtils.get(EventType.STOP, "removing batteries"));
                handleTurn();
            }
            else if(batteriesToRemove < 0){
                logger.error("Crew members cannot be negative");
            }
            else{
                game.setPlayer(memento);
                sendMessage("You " + LogUtils.get(EventType.REMOVE_BATTERY, xExt, yExt));
            }
        } catch (InvalidIndexException | EmptyCoordinatesException | NoSuchElementException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage());
        }catch(NumberFormatException | IndexOutOfBoundsException e){
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes");
        }
    }
}
