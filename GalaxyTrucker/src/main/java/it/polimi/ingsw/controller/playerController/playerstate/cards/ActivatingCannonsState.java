package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class ActivatingCannonsState extends PlayerState {

    public ActivatingCannonsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xCannon>(4-10), <yCannon>(5-9), <xBattery>(4-10), <yBattery>(5-9)",
                "activate your cannons"), this::activateCannonCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop activating your cannons"), this::stopActivatingCannons);
    }
    
    private void activateCannonCommand(InputCommand inputCommand) {
        try{
            //0
            int xCannonExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int xCannon = xConverter(xCannonExt);

            //1
            int yCannonExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int yCannon = yConverter(yCannonExt);

            //2
            int xBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int xBattery = xConverter(xBatteryExt);

            //3
            int yBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
            int yBattery = yConverter(yBatteryExt);

            getPlayer().getShip().activateCannon(new Coordinates(xCannon, yCannon), new Coordinates(xBattery, yBattery));

            messageBean.setPlayer(getPlayer());
            sendMessage("You activated the Cannons at " + xCannonExt + " and " + yCannonExt);
        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        } catch(NumberFormatException | IndexOutOfBoundsException e){}
        sendErrorMessage("Invalid attributes");
    }
    
    private void stopActivatingCannons(InputCommand command) {
        sendMessage("You stopped activating your cannons");
        handleTurn();
    }

    @Override
    protected void automaticAction() {

    }
}
