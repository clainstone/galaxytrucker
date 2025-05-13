package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class ChoosingToLandState extends PlayerState {

    public ChoosingToLandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);

    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.CH,
                "<choose>(yes|no)",
                "now you can decide to land"), this::chooseToLandCommand);
    }

    private void chooseToLandCommand(InputCommand inputCommand){
        getPlayer().setDecidedToLand(false);
        try{

            //0
            String attribute = inputCommand.getAttributesList().get(0);

            if(attribute.equals("yes")){
                getPlayer().setDecidedToLand(true);
                messageBean.setPlayer(getPlayer());
                sendMessage("You decided to land");
                playerFiniteStateMachine.transition(PlayerStateName.REMOVING_CREW);
            }
            else if(attribute.equals("no")){
                sendMessage("You decided to not land");
                handleTurn();
            }
            else{
                sendErrorMessage("Invalid attribute");
            }
        }
        catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attribute");
        }
    }

    @Override
    protected void automaticAction() {

    }


}
