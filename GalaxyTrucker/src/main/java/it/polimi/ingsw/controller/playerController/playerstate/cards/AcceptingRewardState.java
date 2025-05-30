package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.rmi.registry.Registry;
import java.util.concurrent.BrokenBarrierException;

/**
 * Represent a state in which a player can accept or decline a reward in the game.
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

    /**
     * Processes the player's command to accept or decline a reward in the game.
     * The method validates the command's attributes and updates the player's status
     * accordingly.
     * @param inputCommand an InputCommand object containing the player's input
     *
     */
    private void acceptRewardCommand(InputCommand inputCommand){
        try{

            //0
            String attribute = inputCommand.getAttributesList().get(0);

            if(attribute.equals("yes")){
                getPlayer().setAcceptedReward(true);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.GENERIC, "has accepted the reward"), messageBean);
                sendMessage(null);
                gameController.getBarrier().await();
            }
            else if(attribute.equals("no")){
                getPlayer().setAcceptedReward(false);
                messageBean.setPlayer(getPlayer());
                registerEvent(LogUtils.get(EventType.GENERIC, "hasn't accepted the reward"), messageBean);
                sendMessage(null);
                gameController.getBarrier().await();
            }
            else{
                sendErrorMessage("Invalid attributes");
            }
        }catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attribute");
        } catch (BrokenBarrierException | InterruptedException e) {
            logger.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void automaticAction() {

        longWait();
        //The player decided to not accept the reward
        getPlayer().setAcceptedReward(false);
        messageBean.setPlayer(getPlayer());
        registerEvent(LogUtils.get(EventType.GENERIC, "hasn't accepted the reward"), messageBean);
        sendMessage(null);
        try {
            gameController.getBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
}
