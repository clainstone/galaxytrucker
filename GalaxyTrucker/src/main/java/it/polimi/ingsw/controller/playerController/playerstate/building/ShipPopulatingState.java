package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.utils.ShipDAO;

import java.util.ArrayList;

/**
 * Represents the state of the player when they are populating a ship with human crew members
 * and aliens.
 */
public class ShipPopulatingState extends PlayerState {
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;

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
    public ShipPopulatingState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        isPurpleAlienPresent = false;
        isBrownAlienPresent = false;
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Adds a human crew member to a specified position on the ship based on the provided input command.
     * The coordinates (x, y) are extracted from the attributes list of the input command.
     * If the operation is successful, the status code will be set to OK and the respective message is sent.
     *
     * @param inputCommand the input command containing attributes that specify the coordinates
     */
    private void addHumanCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();

        try {

            //0
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int x = xConverter(xExt);

            //1
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int y = yConverter(yExt);

            game.getShipByPlayer(getPlayer()).addHumanAt(new Coordinates(x, y));
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.ADD_HUMAN, xExt, yExt), messageBean);
            sendMessage(null, false);
        } catch (InvalidIndexException | EmptyCoordinatesException | AlreadyPresentException |
                 CollectionSizeLimitExceeded e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("invalid input", false);
        }
    }

    /**
     * Adds an alien to a specified position on the ship based on the provided input command.
     *
     * @param inputCommand the input command containing attributes that specify the coordinates
     *                     (x, y) and the color of the alien to be added
     */
    private void addAlienCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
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
                if (alienColor.equals(AlienColor.PURPLE)) {
                    isPurpleAlienPresent = true;
                } else {
                    isBrownAlienPresent = true;
                }
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.ADD_ALIEN, alienColor.toString(), xExt, yExt), messageBean);
                sendMessage(null, false);
            } else {
                game.setPlayer(memento);
                sendErrorMessage("You already have that alien", false);
            }
        } catch (InvalidInputException | EmptyCoordinatesException | CollectionSizeLimitExceeded |
                 InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("invalid input", false);
        }
    }

    /**
     * Handles the stop command during the ship populating phase.
     * If all cabins in the ship are fully occupied, the process is ended,
     * a success message is sent to the player, and the turn is handled.
     * Otherwise, it notifies the player about the insufficient number of humans.
     *
     * @param inputCommand the input command sent by the player.
     */
    private void stopCommand(InputCommand inputCommand) {
        if (checkMembers()) {
            fillBatteries();
            registerEvent(LogUtils.get(EventType.STOP, "populating his ship"), messageBean);
            sendMessage(null, true);
            handleTurn();
        } else {
            sendErrorMessage("Not all cabins have been filled", false);
        }
    }

    /**
     * saves the ship in the local disk, sends the message to the player and switch to the Wait State.
     *
     * @param inputCommand
     */
    private void saveShipCommand(InputCommand inputCommand) {

        //0
        String filename = inputCommand.getAttributesList().getFirst();
        ShipDAO.getInstance().saveShip(filename, game.getShipByPlayer(getPlayer()));
        messageBean.setPlayer(getPlayer());
        sendMessage(null, true);
        handleTurn();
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
     *
     * @return {@code true} if all cabins are full, {@code false} otherwise
     */
    private boolean checkMembers() {
        ArrayList<Cabin> cabins = game.getShipByPlayer(getPlayer()).getCabins();
        for (Cabin cabin : cabins) {
            if (!cabin.isFull()) return false;
        }
        return true;
    }

    /**
     * Refills all the batteries of the player's ship to their maximum charge.
     */
    private void fillBatteries() {
        getPlayer().getShip().fillBatteries();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes already present commands of connection and early land command, it adds human command and stop command.
     * if the level of the game is 2 the alien command gets added
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.HUMAN,
                "<x> <y>",
                "place human"), this::addHumanCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP,
                "",
                "stop populating your ship"), this::stopCommand);

        //Level two actions----------------------------------------------

        if (!game.getIsTrial()) {
            initializeCommand(new CommandDefinition(CommandName.ALIEN,
                    "<x> <y> <color>(p|b)",
                    "place an alien"), this::addAlienCommand);
            initializeCommand(new CommandDefinition(CommandName.TIMER, "", "start the timer"), this::StartNewTimerCommandAfterRocketPlacing);
        }
        //Debug section, this will be used during the demo----------------
        if (game.getComponentPool().isCustomModeEnabled()) {
            initializeCommand(new CommandDefinition(CommandName.SAVE, "<filename>", "save this ship"), this::saveShipCommand);
        }

    }

    /**
     * it populates the ship with humans.
     * Once the cabins are full the player's state is updated to the wait state
     */
    @Override
    protected void automaticAction() {
        longWait();

        //Populates the ship only with humans, then pass the turn
        getPlayer().getShip().populateShipWithHumans();

        registerEvent("fulfilled his ship with humans because he was disconnected", messageBean);

        if (checkMembers()) {
            fillBatteries();
            registerEvent(LogUtils.get(EventType.STOP, "populating his ship"), messageBean);
            messageBean.setPlayer(getPlayer());
            sendMessage(null, true);
            handleTurn();
        } else {
            throw new RuntimeException("The ship should be fulfilled now");
        }

    }


}



