package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.view.DrawCommand;

import java.util.HashMap;


/**
 * The DrawTUICommandMapper class is responsible for mapping various states of the player to their respective
 * drawing commands within a text-based user interface (TUI). This class allows creating associations between
 * player states, command names, and the corresponding draw commands to be executed. It supports both default
 * commands per state and specific commands per state and command name combinations.
 */
public class DrawTUICommandMapper {

    private DrawTUI drawTUI;
    private HashMap<PlayerStateName, HashMap<CommandName, DrawCommand>> drawCommands;
    private HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands;

    public DrawTUICommandMapper(
            HashMap<PlayerStateName, HashMap<CommandName, DrawCommand>> drawCommands,
            HashMap<PlayerStateName, DrawCommand> stateDefaultDrawCommands,
            DrawTUI drawTUI
    ) {
        this.drawCommands = drawCommands;
        this.stateDefaultDrawCommands = stateDefaultDrawCommands;
        this.drawTUI = drawTUI;
    }

    public void start(){
        map();
    }

    private void map(){
        chooseNetworkTechnology(PlayerStateName.CHOOSE_NETWORK_TECHNOLOGY);
        chooseNickname(PlayerStateName.CHOOSE_NICKNAME);


    }

    //This can be called once for every state

    /**
     * Assigns a default drawing command to a specific player state. This mapping ensures that
     * the provided {@code drawCommand} will be executed as the default drawing command when
     * the player enters the specified {@code playerStateName}.
     * @param playerStateName the state of the player to which the default drawing command is assigned
     * @param drawCommand     the drawing command to be set as the default for the given player state
     */
    private void grantStateDefaultCommand(PlayerStateName playerStateName, DrawCommand drawCommand){
        stateDefaultDrawCommands.put(playerStateName, drawCommand);
    }

    /**
     * Maps a specific drawing command to a given player state and command name. This method
     * allows associating a {@link DrawCommand} with a combination of {@link PlayerStateName}
     * and {@link CommandName}, enabling dynamic execution of drawing commands based on the
     * player's current state and sent command.
     */
    private void grantCommands(PlayerStateName playerStateName, CommandName commandName, DrawCommand drawCommand){
        HashMap<CommandName, DrawCommand> commands = drawCommands.get(playerStateName);
        if(commands == null){
            commands = new HashMap<>();
        }
        commands.put(commandName, drawCommand);
        drawCommands.put(playerStateName, commands);
    }

    /**
     * Draw command mapper for the specified state
     */
    private void chooseNetworkTechnology(PlayerStateName playerStateName){

        //This is the view that the player sees when he enters this state
        grantStateDefaultCommand(playerStateName, drawTUI::printNetworkChoice);

        //Note: in this case calls the grantCommands method are not needed.

    }

    private void chooseNickname(PlayerStateName playerStateName){

        grantStateDefaultCommand(playerStateName, drawTUI::printNickChoice);

    }

    private void chooseNumOfPlayers(PlayerStateName playerStateName){

    }

    private void waitLobby(PlayerStateName playerStateName){

    }
}
