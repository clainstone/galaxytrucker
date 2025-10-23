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

/**
 * Represents the state in which a player needs to activate engines of his ship.
 */
public class ActivatingEnginesState extends PlayerState {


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
    public ActivatingEnginesState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    /**
     * Activates the ship's engine using the specified engine and battery coordinates provided
     * through the input command.
     *
     * @param inputCommand the input command containing the attributes for engine and battery
     *                     coordinates
     */
    private void activateEngineCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {

            //0
            int xEngineExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int xEngine = xConverter(xEngineExt);

            //1
            int yEngineExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int yEngine = yConverter(yEngineExt);

            //2
            int xBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int xBattery = xConverter(xBatteryExt);

            //3
            int yBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
            int yBattery = yConverter(yBatteryExt);

            getPlayer().getShip().activateEngine(new Coordinates(xEngine, yEngine), new Coordinates(xBattery, yBattery));

            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.ACTIVATE_ENGINE, xEngineExt, yEngineExt, xBatteryExt, yBatteryExt), messageBean);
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
     * Stops the activation process for the ship's engines and transitions
     * to the next turn.
     *
     * @param inputCommand the input command
     */
    private void stopActivatingEngineCommand(InputCommand inputCommand) {
        registerEvent(LogUtils.get(EventType.STOP, "activating engines"), messageBean);
        sendMessage(null, true);
        handleTurn();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the connection commands, the early land command and the AE command (Activate Engine) and the ST command (stop activating command).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xEngine> <yEngine> <xBattery> <yBattery>",
                "activate engine"), this::activateEngineCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP,
                "",
                "stop activating"), this::stopActivatingEngineCommand);
    }

    /**
     * executes the StopActivatingEngineCommand after a delay of 2 seconds.
     * it happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        stopActivatingEngineCommand(null);
    }
}
