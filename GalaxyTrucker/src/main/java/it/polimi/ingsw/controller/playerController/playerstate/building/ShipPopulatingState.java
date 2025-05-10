package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.Battery;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents the state of the player when they are populating a ship with human crew members
 * and aliens.
 */
public class ShipPopulatingState extends PlayerState {
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;

    public ShipPopulatingState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        isPurpleAlienPresent = false;
        isBrownAlienPresent = false;
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.HUM,
                "<x>(1-7), <y>(1-5)",
                "place a human"), this::addHumanCommand);
        initializeCommand(new CommandDefinition(CommandName.AL,
                "<x>(1-7), <y>(1-5), <color>(p|b)",
                "place an alien"), this::addAlienCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop populating your ship"), this::stopCommand);
    }

    @Override
    protected void automaticAction() {

    }

    /**
     * Adds a human crew member to a specified position on the ship based on the provided input command.
     * The coordinates (x, y) are extracted from the attributes list of the input command.
     * If the operation is successful, the status code will be set to OK and the respective message is sent.
     *
     * @param inputCommand the input command containing attributes that specify the coordinates
     */
    private void addHumanCommand(InputCommand inputCommand) {
        try {

            //0
            int x = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int y = Integer.parseInt(inputCommand.getAttributesList().get(1));

            game.getShipByPlayer(getPlayer()).addHumanAt(new Coordinates(x, y));
            messageBean.setPlayer(getPlayer());
            messageBean.setStatusCode(StatusCode.OK);
            send(messageBean);
        } catch (InvalidIndexException | EmptyCoordinatesException | AlreadyPresentException |
                 CollectionSizeLimitExceeded e) {
            messageBean.setPrompt(e.getMessage());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            messageBean.setPrompt("Invalid input");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }


    /**
     * Adds an alien to a specified position on the ship based on the provided input command.
     *
     * @param inputCommand the input command containing attributes that specify the coordinates
     *                     (x, y) and the color of the alien to be added
     */
    private void addAlienCommand(InputCommand inputCommand) {
        try {
            //0
            int x = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int y = Integer.parseInt(inputCommand.getAttributesList().get(1));

            //2
            AlienColor alienColor = colorParser(inputCommand.getAttributesList().get(2));
            if ((alienColor.equals(AlienColor.BROWN) && !isBrownAlienPresent) || (alienColor.equals(AlienColor.PURPLE) && !isPurpleAlienPresent)) {
                game.getShipByPlayer(getPlayer()).addAlienAt(new Coordinates(x, y), alienColor);
                if(alienColor.equals(AlienColor.PURPLE)) {
                    isPurpleAlienPresent = true;
                }
                else {
                    isBrownAlienPresent = true;
                }
                messageBean.setPlayer(getPlayer());
                messageBean.setStatusCode(StatusCode.OK);
                send(messageBean);
            } else {
                messageBean.setPrompt("You already have that alien");
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                send(messageBean);
            }

        } catch (InvalidInputException | EmptyCoordinatesException | CollectionSizeLimitExceeded |
                 InvalidIndexException e) {
            messageBean.setPrompt(e.getMessage());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            messageBean.setPrompt("Invalid input");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }

    private void stopCommand(InputCommand inputCommand) {
        if(checkMembers()){
            messageBean.setStatusCode(StatusCode.OK);
            send(messageBean);
            gameController.handleTurn();
            playerFiniteStateMachine.transition(PlayerStateName.WAIT);
        }
        else{
            messageBean.setPrompt("Not enough members");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }

    /**
     * Parses a string input to determine the corresponding alien color.
     *
     * @param string the input string representing the color of the alien
     * @return the corresponding {@link AlienColor} if the input string is valid
     * @throws InvalidInputException if the input string does not correspond to a valid alien color
     */
    private AlienColor colorParser(String string) throws InvalidInputException {
        if (string.equals("b")) return AlienColor.BROWN;
        else if (string.equals("p")) return AlienColor.PURPLE;
        else throw new InvalidInputException("Invalid alien color");
    }

    /**
     * Checks whether all cabins in the current player's ship are fully occupied.
     * @return {@code true} if all cabins are full, {@code false} otherwise
     */
    private boolean checkMembers(){
        ArrayList<Cabin> cabins = game.getShipByPlayer(getPlayer()).getCabins();
        for(Cabin cabin : cabins){
            if(!cabin.isFull()) return false;
        }
        return true;
    }


}



