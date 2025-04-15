package it.polimi.ingsw.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.controller.Controller;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingStateTrial;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.model.player.RocketColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

//non é uno stato bloccante, non serve che tutti i player arrivino alla fine per passare a quello successivo
public class ChoosingRocketState extends PlayerState {
    public ChoosingRocketState() {
    }

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("CHOOSING_ROCKET_STATE");
        waitBeforeStart();
        if (isSuperUser()) prepareContext();
    }

    @Override
    public void prepareContext() {
        setSomeoneSaidStart(false);
        addRocketColors();
        clearCommandMapToAll();
        grantCommandToAllPlayers("START", this::StartGameCommand);
        getPlayerFiniteStateMachine().getCommonLock().notifyAll();
    }

    @Override
    public void changeContext() {
        new Thread(() -> {
            int remainingRockets;
            GameContextBean gameContextBean = getGame().getGameContextBean();
            //could be useful to use a synchronized statement
            while (true) {
                remainingRockets = gameContextBean.getRemainingRocketColor().size();
                if (remainingRockets == 4 - getGame().getNumOfCurrentPlayers()) {
                    Object commonLock = getPlayerFiniteStateMachine().getCommonLock();
                    commonLock.notifyAll();
                    break;
                } else
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
            }
        }).start();

    }

    @Override
    public void waitBeforeStart() {
        new Thread(() -> {
            try {
                getPlayerFiniteStateMachine().getCommonLock().wait();
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for common lock");
            }
            MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
            messageBean.setPrompt("Say 'start' to start the game");
        }).start();
    }

    @Override
    public void waitBeforeTransition() {
        new Thread(() -> {
            try {
                getPlayerFiniteStateMachine().getCommonLock().wait();
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for common lock");
            }
            if(getGame().isTrial()) getPlayerFiniteStateMachine().transition(new BuildingState(getGame(), getPlayerFiniteStateMachine()));
            else getPlayerFiniteStateMachine().transition(new BuildingStateTrial(getGame(), getPlayerFiniteStateMachine()));
        }).start();
    }

    private void addRocketColors() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        ArrayList<RocketColor> rocketColors = new ArrayList<>();
        rocketColors.add(RocketColor.BLUE);
        rocketColors.add(RocketColor.RED);
        rocketColors.add(RocketColor.YELLOW);
        rocketColors.add(RocketColor.GREEN);
        gameContextBean.setRemainingRocketColor(rocketColors);
    }

    //il gamecontext bean andrebbe inizializzato ogni qualvolta si passa da uno stato all'altro
    private void setSomeoneSaidStart(Boolean bool) {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        gameContextBean.setSomeoneSaidStart(bool);
    }

    private void StartGameCommand(InputMessage inputMessage) {
        synchronized (getGame().getGameContextBean()) {
            Boolean someoneSaidStart = getGame().getGameContextBean().getSomeoneSaidStart();
            if (!someoneSaidStart) {
                getGame().getGameContextBean().setSomeoneSaidStart(true);
                clearCommandMapToAll();
                grantCommandToAllPlayers("CHOOSE", this::ChooseRocketCommand);
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                messageBean.setPrompt("Someone Said Start, the game is started");
                sendToAll(messageBean);
            } else {
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                messageBean.setPrompt("Someone already said Start");
                send(messageBean);
            }
        }
    }

    private void ChooseRocketCommand(InputMessage inputMessage) {
        RocketColor rocketColor = null;
        try {
            rocketColor = RocketColor.valueOf(inputMessage.getAttributesMap().get("attribute1"));
        } catch (IllegalArgumentException e) {
            MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
            messageBean.setPrompt("This rocket color does not exist, try again");
            return;
        }
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                Player player = getPlayerFiniteStateMachine().getPlayer();
                player.setRocketColor(rocketColor);
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                messageBean.setPrompt("You have selected rocket color :" + rocketColor.toString());
                messageBean.setChoosenRocketColor(rocketColor);
                send(messageBean);
                waitBeforeTransition();
                if (isSuperUser()) changeContext();
            } else {
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                messageBean.setPrompt("This rocket has already been taken, try again");
                return;
            }

        }

    }


}


