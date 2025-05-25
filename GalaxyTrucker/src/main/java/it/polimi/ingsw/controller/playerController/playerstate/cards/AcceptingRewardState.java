package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.concurrent.BrokenBarrierException;

/**
 * Represent a state in which a player has the option to accept or decline a reward in the game.
 */
public class AcceptingRewardState extends PlayerState {

    public AcceptingRewardState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CH,
                "<choose>(yes|no)",
                "now you can decide to accept the reward"), this::acceptRewardCommand);
    }

    private void acceptRewardCommand(InputCommand inputCommand){
        try{

            //0
            String attribute = inputCommand.getAttributesList().get(0);

            if(attribute.equals("yes")){
                getPlayer().setAcceptedReward(true);
                messageBean.setPlayer(getPlayer());
                sendMessage("You accepted the reward");
                gameController.getBarrier().await();
            }
            else if(attribute.equals("no")){
                getPlayer().setAcceptedReward(false);
                messageBean.setPlayer(getPlayer());
                sendMessage("You didn't accepted the reward");
                gameController.getBarrier().await();
            }
            else{
                sendErrorMessage("Invalid attributes");
            }
        }catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attribute");
        } catch (BrokenBarrierException | InterruptedException e) {
            logger.error(e.getMessage());
        }
    }

    @Override
    protected void automaticAction() {

    }
}
