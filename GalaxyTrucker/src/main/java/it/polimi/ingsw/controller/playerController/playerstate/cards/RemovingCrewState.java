package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.NoSuchElementException;

public class RemovingCrewState extends PlayerState {

    private int crewToRemove;

    public RemovingCrewState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        crewToRemove = getPlayer().getCrewMembersToBeRemoved();
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x>(4-10), <y>(5-9)", "remove crew member"), this::removeCrewMemberCommand);
    }

    private void removeCrewMemberCommand(InputCommand inputCommand) {
        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            getPlayer().getShip().removeCrewMember(new Coordinates(x,y));
            getPlayer().decreaseCrewMemberToRemove();
            crewToRemove--;
            messageBean.setPlayer(getPlayer());
            if(crewToRemove == 0){
                sendMessage("You removed all required crew members");
                handleTurn();
            }
            else if(crewToRemove < 0){
                logger.error("Crew members cannot be negative");
            }
            else{
                sendMessage("You removed a crew member at" + new Coordinates(xConverterReverse(x),yConverterReverse(y)));
            }
        } catch (InvalidIndexException | EmptyCoordinatesException  | NotFoundException e) {
            sendErrorMessage(e.getMessage());
        }catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attributes");
        }

    }


    @Override
    protected void automaticAction() {

    }
}
