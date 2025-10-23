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
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Handles the removal of crew members from every interconnected cabin. This state is necessary for the game logic
 * of the Epidemic card.
 */
public class RemovingCrewEpidemicState extends PlayerState {
    private ArrayList<Cabin> nonEmptyConnectedCabins;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online,
     * it also checks if there are Cabins where CrewMembers can be removed,
     * if not then an Error Message is sent.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public RemovingCrewEpidemicState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        nonEmptyConnectedCabins = getPlayer().getShip().getCommunicatingCabins().stream().filter((el) -> !el.isEmpty()).collect(Collectors.toCollection(ArrayList::new)
        );

        //It is checked by the turn handler
        if (nonEmptyConnectedCabins.isEmpty()) logger.error("Invalid behaviour");
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Processes a command to remove a crew member from a specified cabin.
     * The cabin is identified by its coordinates provided as attributes of the {@code inputCommand}.
     * Performs validation to ensure the coordinates are valid and correspond to a connected cabin.
     *
     * @param inputCommand the command containing the attributes (x, y coordinates) specifying the cabin location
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

            if (isAConnectedCabin(new Coordinates(x, y))) {
                removeFromConnectedCabin(new Coordinates(x, y));
                getPlayer().getShip().removeCrewMember(new Coordinates(x, y));

                messageBean.setPlayer(getPlayer());

                registerEvent(LogUtils.get(EventType.REMOVE_CREW_MEMBER, xConverterReverse(x), yConverterReverse(y)), messageBean);
                if (nonEmptyConnectedCabins.isEmpty()) {
                    registerEvent(LogUtils.get(EventType.STOP, "removing crew members from interconnected cabins"), messageBean);
                    sendMessage(null, true);
                    handleTurn();
                } else {
                    sendMessage(null, false);
                }
            } else {
                game.setPlayer(memento);
                sendErrorMessage("This is not a cabin where you can remove a crew member", false);
            }

        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        } catch (InvalidIndexException | EmptyCoordinatesException | NotFoundException e) {
            logger.error("Invalid behaviour because of the check done by the caller", e);
        }
    }

    /**
     * Checks if the given coordinates correspond to a connected cabin.
     * Iterates through the list of non-empty connected cabins and compares their coordinates with the specified input.
     *
     * @param coordinates the coordinates to check for a connected cabin
     * @return true if the coordinates match a connected cabin, false otherwise
     */
    private boolean isAConnectedCabin(Coordinates coordinates) {
        for (Cabin cabin : nonEmptyConnectedCabins) {
            if (cabin.getCoordinates().equals(coordinates)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes a cabin from the list of non-empty connected cabins based on the given coordinates.
     * Iterates through the list of connected cabins and identifies the cabin matching the specified coordinates.
     * If such a cabin is found, it is removed from the list.
     *
     * @param coordinates the coordinates of the cabin to be removed
     */
    private void removeFromConnectedCabin(Coordinates coordinates) {
        Cabin foundCabin = null;
        for (Cabin cabin : nonEmptyConnectedCabins) {
            if (cabin.getCoordinates().equals(coordinates)) {
                foundCabin = cabin;
                break;
            }
        }
        if (foundCabin != null) nonEmptyConnectedCabins.remove(foundCabin);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes Playerstate's default commands and adds the RM command (RemoveCrewmMember).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove crew member"), this::removeCrewMemberCommand);
    }

    /**
     * if the players is not online or is crashed the state automatically removes a creaw member from every interconnected cabin.
     */
    @Override
    protected void automaticAction() {


        for (Cabin cabin : nonEmptyConnectedCabins) {
            Coordinates coordinates = cabin.getCoordinates();
            try {
                getPlayer().getShip().removeCrewMember(coordinates);
            } catch (InvalidIndexException | EmptyCoordinatesException | NotFoundException e) {
                throw new RuntimeException("This automatic action should not throw an exception");
            }
            registerEvent(LogUtils.get(EventType.REMOVE_CREW_MEMBER, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean);
        }
        registerEvent(LogUtils.get(EventType.STOP, "removing crew members from interconnected cabins"), messageBean);
        messageBean.setPlayer(getPlayer());
        sendMessage(null, true);

        handleTurn();
    }


}
