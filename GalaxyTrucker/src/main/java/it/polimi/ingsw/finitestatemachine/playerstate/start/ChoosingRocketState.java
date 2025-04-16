package it.polimi.ingsw.finitestatemachine.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingState;
import it.polimi.ingsw.finitestatemachine.playerstate.building.BuildingStateTrial;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.model.player.RocketColor;

import java.util.ArrayList;
import java.util.concurrent.BrokenBarrierException;

//per andare al successivo un player deve dire "via"
public class ChoosingRocketState extends PlayerState {
    public ChoosingRocketState() {
    }

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("CHOOSING_ROCKET_STATE");
        if (isSuperUser()) prepareContext();
        waitBeforeStart();

    }

    @Override
    public void prepareContext() {
        setSomeoneSaidStart(false);
        addRocketColors();
    }

    @Override
    public void changeContext() {

    }

    @Override
    public void waitBeforeStart() {
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        grantCommand("START", this::StartGameCommand);
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        messageBean.setPrompt("Type 'start' to start the game");
        send(messageBean);
    }

    @Override
    public void waitBeforeTransition() {
            try {
                getPlayerFiniteStateMachine().getCyclicBarrier().await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException();
            }
            if (getGame().isTrial())
                getPlayerFiniteStateMachine().transition(new BuildingState(getGame(), getPlayerFiniteStateMachine()));
            else
                getPlayerFiniteStateMachine().transition(new BuildingStateTrial(getGame(), getPlayerFiniteStateMachine()));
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
            MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
            if (!someoneSaidStart) {
                messageBean.setPrompt("Someone Said Start, the game is started");
                sendToAll(messageBean);
                getGame().getGameContextBean().setSomeoneSaidStart(true);
                grantCommandToAllPlayers("CHOOSE", this::ChooseRocketCommand); //ok puó essere eseguito una sola volta
            } else {
                messageBean.setPrompt("Someone already said 'Start'"); //non lo levo il comando start
                send(messageBean);
            }
        }
    }

    private void ChooseRocketCommand(InputMessage inputMessage) {
        RocketColor rocketColor = null;
        try {
            rocketColor = RocketColor.valueOf(inputMessage.getAttributesMap().get("attribute1"));
        } catch (IllegalArgumentException e) {
            MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
            messageBean.setPrompt("This rocket color does not exist, try again");
            send(messageBean);
            return;
        }
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                Player player = getPlayerFiniteStateMachine().getPlayer();
                player.setRocketColor(rocketColor);
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
                messageBean.setPrompt("You have selected rocket color :" + rocketColor.toString());
                messageBean.setChoosenRocketColor(rocketColor);
                send(messageBean);
                if (isSuperUser()) changeContext();
                waitBeforeTransition();

            } else {
                MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
                messageBean.setPrompt("This rocket has already been taken, try again");
                send(messageBean);
            }

        }

    }


}


