package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * Represents a state in which the player is tasked with removing a specified number of crew members
 * from their ship.
 * The state provides functionality to handle commands related to removing crew members and ensures
 * that the correct number of removals is executed.
 */
public class RemovingCrewState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public RemovingCrewState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        logger.info(getPlayer().getCrewMembersToBeRemoved() + "INFOOOOOOO");
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Processes the command to remove a crew member from the player's ship at the specified
     * coordinates.
     *
     * @param inputCommand the command containing the attributes (x and y coordinates)
     *                     that specify the location of the crew member to be removed
     */
    private void removeCrewMemberCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            getPlayer().getShip().removeCrewMember(new Coordinates(x, y));
            getPlayer().decreaseCrewMemberToRemove();
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVE_CREW_MEMBER, xExt, yExt), messageBean);
            if (getPlayer().getCrewMembersToBeRemoved() == 0) {
                sendMessage(null, true);
                handleTurn();
            } else if (getPlayer().getCrewMembersToBeRemoved() < 0) {
                logger.error("Crew members cannot be negative");
                throw new RuntimeException("Crew members cannot be negative");
            } else {
                sendMessage(null, false);
            }
        } catch (InvalidIndexException | EmptyCoordinatesException | NotFoundException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        }

    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes PlayerState's default commands, it also adds the RM command (remove CrewMemberCommand)
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove crew member"), this::removeCrewMemberCommand);
    }

    /**
     * if the player disconnects or crashes the State automatically removes the specified number of crew members from the ship.
     * it happens only if the player is not online.
     */
    @Override
    protected void automaticAction() {

        ArrayList<Coordinates> crewRemoved = getPlayer().getShip().removeCrewMembers(getPlayer().getCrewMembersToBeRemoved());
        for (Coordinates coordinates : crewRemoved) {
            registerEvent(LogUtils.get(EventType.REMOVE_CREW_MEMBER, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean);
        }
        messageBean.setPlayer(getPlayer());
        registerEvent(LogUtils.get(EventType.STOP, "removing crew members"), messageBean);
        sendMessage(null, true);
        handleTurn();
    }
}
