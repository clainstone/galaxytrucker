package it.polimi.ingsw.client.tui;

import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.client.DrawCommand;
import it.polimi.ingsw.controller.playerController.PlayerStateName;

import java.util.HashMap;


/**
 * The DrawTUICommandMapper class is responsible for mapping various states of the player to their respective
 * drawing commands within a text-based user interface. This class allows creating associations between
 * player states, command names, and the corresponding draw commands to be executed.
 */
public class DrawTUICommandMapper {

    private final DrawTUI drawTUI;
    private final HashMap<CommandName, DrawCommand> drawCommands;
    private final HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands;

/*================================CONSTRUCTORS AREA==================================*/
    public DrawTUICommandMapper(
            HashMap<CommandName, DrawCommand> drawCommands,
            HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands,
            DrawTUI drawTUI
    ) {
        this.drawCommands = drawCommands;
        this.stateDefaultDrawCommands = stateDefaultDrawCommands;
        this.drawTUI = drawTUI;
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void start() {
        mapStateDefaultCommands();
        mapCommands();
    }

    /**
     * Maps each {@link PlayerStateName} to its corresponding default {@link DrawCommand}.
     */
    private void mapStateDefaultCommands() {
        grantStateDefaultCommand(PlayerStateName.CHOOSING_ROCKET, drawTUI::printRemainingRockets);
        grantStateDefaultCommand(PlayerStateName.EMPTY_HAND, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.BUSY_HAND, drawTUI::printShipAndHand);
        grantStateDefaultCommand(PlayerStateName.CHECK_SHIP, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.DEFEATED, drawTUI::printDefeated);
        grantStateDefaultCommand(PlayerStateName.POPULATING_SHIP, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.BUILDING_SHIP_FIX, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.PLACING_ROCKET, drawTUI::printFlightBoard);
        grantStateDefaultCommand(PlayerStateName.END, drawTUI::printEnd);
        grantStateDefaultCommand(PlayerStateName.TURN_CARD, drawTUI::printDeckTop);
        grantStateDefaultCommand(PlayerStateName.CHOOSING_PLANET, drawTUI::printCurrentCard);
        grantStateDefaultCommand(PlayerStateName.MOVING_GOODS, drawTUI::printShipAndGoodsToLoad);
        grantStateDefaultCommand(PlayerStateName.ACTIVATING_CANNONS, drawTUI::printShipAndCurrentCard);
        grantStateDefaultCommand(PlayerStateName.METEOR_ACTIVATING_CANNONS, drawTUI::printShipAndCurrentCardAndDice);
        grantStateDefaultCommand(PlayerStateName.ACTIVATING_ENGINES, drawTUI::printShipAndCurrentCard);
        grantStateDefaultCommand(PlayerStateName.REMOVING_CREW, drawTUI::printShipAndCrewToRemove);
        grantStateDefaultCommand(PlayerStateName.FLYING_SHIP_FIX, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.ACTIVATING_SHIELDS, drawTUI::printShipAndCurrentCardAndDice);
        grantStateDefaultCommand(PlayerStateName.ROLL_DICE, drawTUI::printDices);
        grantStateDefaultCommand(PlayerStateName.CHOOSING_TO_LAND, drawTUI::printCurrentCard);
        grantStateDefaultCommand(PlayerStateName.REMOVING_GOODS, drawTUI::printShipAndGoodsToRemove);
        grantStateDefaultCommand(PlayerStateName.REMOVING_BATTERIES, drawTUI::printShipAndBatteriesToRemove);
        grantStateDefaultCommand(PlayerStateName.CALCULATING_EXPOSED_CONNECTORS, drawTUI::printShip);
        grantStateDefaultCommand(PlayerStateName.ACCEPTING_REWARD, drawTUI::printCurrentCard);
        grantStateDefaultCommand(PlayerStateName.REMOVING_CREW_EPIDEMIC, drawTUI::printShipAndCurrentCard);
        grantStateDefaultCommand(PlayerStateName.WAIT, drawTUI::printCurrentCardControlled);
    }

    /**
     * Maps specific {@link CommandName} constants to their corresponding {@link DrawCommand} implementations.
     */
    private void mapCommands() {
        grantCommand(CommandName.PLAYERS, drawTUI::printPlayers);
        grantCommand(CommandName.UN, drawTUI::printUncoveredTiles);
        grantCommand(CommandName.BOARD, drawTUI::printComplexFlightBoard);
        grantCommand(CommandName.SHIP, drawTUI::printShipAndInfo);
    }

    /**
     * Associates a default {@link DrawCommand} with a specific {@link PlayerStateName}.
     * This allows defining a drawing command to be executed by default when the player transitions
     * into the specified state, providing a default rendering logic for that state in the UI.
     *
     * @param playerStateName the state of the player for which the default drawing command should be assigned
     * @param drawCommand     the drawing command to be executed as the default for the specified player state
     */
    private void grantStateDefaultCommand(PlayerStateName playerStateName, DrawCommand drawCommand) {
        stateDefaultDrawCommands.put(playerStateName, drawCommand);
    }

    /**
     * Maps a specific {@link CommandName} to a corresponding {@link DrawCommand} for execution.
     * This association allows the application to execute the correct drawing command when
     * triggered by the given command name.
     *
     * @param commandName the name of the command to be associated with the specified drawing command
     * @param drawCommand the drawing command to be executed when the specified command name is triggered
     */
    private void grantCommand(CommandName commandName, DrawCommand drawCommand) {
        drawCommands.put(commandName, drawCommand);
    }
}
