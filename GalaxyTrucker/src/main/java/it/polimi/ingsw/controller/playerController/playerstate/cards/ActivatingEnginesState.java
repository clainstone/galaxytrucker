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

public class ActivatingEnginesState extends PlayerState {

    public ActivatingEnginesState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.AS,
                "<xEngine>(4-10), <yEngine>(5-9), <xBattery>(4-10), <yBattery>(5-9)",
                "activate your engine"), this::activateEngineCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop activating your engine"), this::stopActivatingEngineCommand);
    }

    @Override
    protected void automaticAction() {

    }
    
    private void activateEngineCommand(InputCommand inputCommand){
        try{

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
            sendMessage("You activated the Engines at " + xEngineExt + " and " + yEngineExt);
        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        } catch(NumberFormatException | IndexOutOfBoundsException e){}
        sendErrorMessage("Invalid attributes");
    }
    
    private void stopActivatingEngineCommand(InputCommand inputCommand){
        sendMessage("You stopped activating your engines");
        handleTurn();
    }
}
