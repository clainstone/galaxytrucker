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
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class RemovingCrewEpidemicState extends PlayerState {
    private ArrayList<Cabin> nonEmptyConnectedCabins;

    public RemovingCrewEpidemicState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
         nonEmptyConnectedCabins = getPlayer().getShip().getCommunicatingCabins().stream().filter((el)->!el.isEmpty()).collect(Collectors.toCollection(ArrayList::new)
        );
        if(nonEmptyConnectedCabins.isEmpty()) logger.error("Invalid behaviour");
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<x>(4-10), <y>(5-9)", "remove crew member"), this::removeCrewMemberCommand);
    }

    private void removeCrewMemberCommand(InputCommand inputCommand) {
        try{

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            if(isAConnectedCabin(new Coordinates(x, y))) {
                removeFromConnectedCabin(new Coordinates(x, y));
                getPlayer().getShip().removeCrewMember(new Coordinates(x,y));

                messageBean.setPlayer(getPlayer());

                messageBean.setPrompt("You removed crew member at "+new Coordinates(x,y));
                if(nonEmptyConnectedCabins.isEmpty()){
                    sendMessage("You removed all crew members from interconnected cabins");
                    handleTurn();
                }
                else{
                    sendMessage("");
                }
            }
            else{
                sendErrorMessage("This is not a cabin where you can remove a crew member");
            }

        }
        catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attributes");
        } catch (InvalidIndexException | EmptyCoordinatesException | NotFoundException e) {
            logger.error("Invalid behaviour because of the check done by the caller", e);
        }
    }

    private boolean isAConnectedCabin(Coordinates coordinates) {
        for(Cabin cabin : nonEmptyConnectedCabins) {
            if(cabin.getCoordinates().equals(coordinates)) {
                return true;
            }
        }
        return false;
    }

    private void removeFromConnectedCabin(Coordinates coordinates) {
        Cabin foundCabin=null;
        for(Cabin cabin : nonEmptyConnectedCabins) {
            if(cabin.getCoordinates().equals(coordinates)) {
                foundCabin = cabin;
                break;
            }
        }
        if(foundCabin!=null) nonEmptyConnectedCabins.remove(foundCabin);
    }


    @Override
    protected void automaticAction() {

    }
}
