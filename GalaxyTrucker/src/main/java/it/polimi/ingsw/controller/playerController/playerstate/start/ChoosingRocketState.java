package it.polimi.ingsw.controller.playerController.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.turnHandler.TurnHandler;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandStateTrial;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;

import java.util.ArrayList;

public class ChoosingRocketState extends PlayerState {
    public ChoosingRocketState() {
    }

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        //each time the state changes the name to be sent to the views is set
        setName("CHOOSING_ROCKET", messageBean);
        grantCommand("CHOOSE_ROCKET_COMMAND", this::ChooseRocketCommand);
        messageBean.addCommand("CHOOSE_ROCKET_COMMAND");
        messageBean.setPrompt("Choose a rocket");
        synchronized (getGame().getGameContextBean()) {
            messageBean.setGameContextBean(getGame().getGameContextBean());
        }
        send(messageBean);
    }

    private void ChooseRocketCommand(InputMessage inputMessage) {
        RocketColor rocketColor = null;
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputMessage.getMessageId()); //is useful to enable/disable the ability for the player to enter or not enter commands
        if (getPlayer().getRocketColor() != null) {
            messageBean.setPrompt("You can't choose a rocket again, wait");
            send(messageBean);
            return;
        }
        try {
            rocketColor = RocketColor.valueOf(inputMessage.getAttributesMap().get("color"));
        } catch (IllegalArgumentException e) {
            messageBean.setPrompt("This rocket color does not exist, try again");
            send(messageBean);
            return;
        }
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                messageBean.setGameContextBean(gameContextBean);
                Player player = getPlayer();
                player.setRocketColor(rocketColor);
                messageBean.setPrompt("You have selected rocket color :" + rocketColor.toString());
                messageBean.setPlayer(player);
                send(messageBean);
            } else {
                messageBean.setPrompt("This rocket has already been taken, try again");
                send(messageBean);
                return;
            }
            TurnHandler turnHandler = getTurnHandler();
            turnHandler.handleTurn();
        }

    }
}


