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
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.HUM,
                "<x>(4-10), <y>(5-9)",
                "place a human"), this::addHumanCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop populating your ship"), this::stopCommand);

        //Level two actions----------------------------------------------

        if(!game.getIsTrial()) initializeCommand(new CommandDefinition(CommandName.AL,
                "<x>(4-10), <y>(5-9), <color>(p|b)",
                "place an alien"), this::addAlienCommand);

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
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            game.getShipByPlayer(getPlayer()).addHumanAt(new Coordinates(x, y));
            messageBean.setPlayer(getPlayer());
            sendMessage("You correctly added a human to the ship");
        } catch (InvalidIndexException | EmptyCoordinatesException | AlreadyPresentException |
                 CollectionSizeLimitExceeded e) {
            sendErrorMessage(e.getMessage());
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            sendErrorMessage("invalid input");
        }
    }


    /**
     * Adds an alien to a specified position on the ship based on the provided input command.
     * @param inputCommand the input command containing attributes that specify the coordinates
     *                     (x, y) and the color of the alien to be added
     */
    private void addAlienCommand(InputCommand inputCommand) {
        try {
            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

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
                sendMessage("You correctly added a alien to the ship");
            } else {
                sendErrorMessage("You already have that alien");
            }
        } catch (InvalidInputException | EmptyCoordinatesException | CollectionSizeLimitExceeded |
                 InvalidIndexException e) {
            sendErrorMessage(e.getMessage());
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            sendErrorMessage("invalid input");
        }
    }

    /**
     * Handles the stop command during the ship populating phase.
     * If all cabins in the ship are fully occupied, the process is ended,
     * a success message is sent to the player, and the turn is handled.
     * Otherwise, it notifies the player about the insufficient number of humans.
     * @param inputCommand the input command sent by the player.
     */
    private void stopCommand(InputCommand inputCommand) {
        if(checkMembers()){
            fillBatteries();
            sendMessage("You ended populating your ship");
            handleTurn();
        }
        else{
            sendMessage("Not enough humans");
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

    /**
     * Refills all the batteries of the player's ship to their maximum charge.
     */
    private void fillBatteries(){
        getPlayer().getShip().fillBatteries();
    }


}



