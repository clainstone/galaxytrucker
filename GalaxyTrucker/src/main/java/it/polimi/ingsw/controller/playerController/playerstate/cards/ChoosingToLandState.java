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
    private final String ABANDONED_SHIP_CARD_NAME = "ABANDONED_SHIP_CARD";
    private final String ABANDONED_STATION_CARD_NAME = "ABANDONED_STATION_CARD";

    private int crewToBeRemoved;


    public ChoosingToLandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        crewToBeRemoved = getPlayer().getCrewMembersToBeRemoved();

    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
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
                if(game.getAttributeExtractorVisitor().getName().equals(ABANDONED_SHIP_CARD_NAME)){

                    if(getPlayer().getShip().getNumOfCrewMembers() >= crewToBeRemoved) {
                        playerFiniteStateMachine.transition(PlayerStateName.REMOVING_CREW);
                    }
                    else{
                        getPlayer().setDecidedToLand(false);
                        sendMessage("You can't land because you don't have enough crew members");
                        handleTurn();
                    }
                }
                else if(game.getAttributeExtractorVisitor().getName().equals(ABANDONED_STATION_CARD_NAME)){
                    getPlayer().setTemporaryGoods(game.getAttributeExtractorVisitor().getGoodsList());
                    playerFiniteStateMachine.transition(PlayerStateName.MOVING_GOODS);
                }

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
