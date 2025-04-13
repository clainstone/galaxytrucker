package it.polimi.ingsw.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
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
        //MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer(), game);
        //messageBean.setPrompt("If you want to start a new game, type 'start'"); questo lo imposti in waitBefore start una volta risvegliato
        //send(messageBean);
    }

    @Override
    public void prepareContext() {
        setSomeoneSaidStart(false);
        addRocketColors();
        clearCommandMapToAll();
        grantCommandToAllPlayers("START" , new StartGameCommand());
        getPlayerFiniteStateMachine().getCommonLock().notifyAll();
    }

    @Override
    public void changeContext() {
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

    public class StartGameCommand implements Command {
        public void execute(InputMessage message) {
            synchronized (getGame().getGameContextBean()) {
                Boolean someoneSaidStart = getGame().getGameContextBean().getSomeoneSaidStart();
                if (!someoneSaidStart) {
                    getGame().getGameContextBean().setSomeoneSaidStart(true);
                    clearCommandMapToAll();
                    grantCommandToAllPlayers("CHOOSE" , new ChooseRocketCommand());
                    MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                    messageBean.setPrompt("Someone Said Start, the game is started");
                    sendToAll(messageBean);
                }
                else{
                    MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer(), getGame());
                    messageBean.setPrompt("Someone already said Start");
                    send(messageBean);
                }
            }
        }

        ;
    }

    public class ChooseRocketCommand implements Command {
        public void execute(InputMessage message) {
        }
    }
}


