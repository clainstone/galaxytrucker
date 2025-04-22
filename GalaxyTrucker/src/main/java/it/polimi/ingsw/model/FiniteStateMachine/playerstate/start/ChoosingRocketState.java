package it.polimi.ingsw.model.FiniteStateMachine.playerstate.start;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.FiniteStateMachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.PlayerState;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.building.BuildingEmptyHandState;
import it.polimi.ingsw.model.FiniteStateMachine.playerstate.building.BuildingEmptyHandStateTrial;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;

import java.util.ArrayList;
import java.util.concurrent.BrokenBarrierException;

//per andare al successivo un player deve dire "via"
public class ChoosingRocketState extends PlayerState {
    public ChoosingRocketState() {
    }

    public ChoosingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("BUILDING_STATE");
        if (isSuperUser()) {
            setSomeoneSaidStart();
            addRocketColors();
        }
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        grantCommand("CHOOSE_ROCKET_COMMAND", this::ChooseRocketCommand);
        messageBean.addCommand("CHOOSE_ROCKET_COMMAND");
        messageBean.setPrompt("Choose a rocket");
        messageBean.setGameContextBean(getGame().getGameContextBean());
        send(messageBean);
    }
    //devi prendere il lock sennò ci sono conflitti
    public void transitionAllPlayers() {
        for (Player player : getGame().getPlayerList()) {
            PlayerFiniteStateMachine finiteStateMachine = player.getFiniteStateMachine();
            if (getGame().isTrial()) {
                finiteStateMachine.transition(new BuildingEmptyHandStateTrial(getGame(), getPlayerFiniteStateMachine()));
            } else finiteStateMachine.transition(new BuildingEmptyHandState(getGame(), getPlayerFiniteStateMachine()));
        }
        GameContextBean gameContextBean = new GameContextBean();
        getGame().setGameContextBean(gameContextBean);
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

    private void setSomeoneSaidStart() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        gameContextBean.setSomeoneSaidStart(false);
    }
    private void StartGameCommand(InputMessage inputMessage) {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            Boolean someoneSaidStart = getGame().getGameContextBean().getSomeoneSaidStart();
            MessageBean messageBean = new MessageBean(getPlayer());
            if (!someoneSaidStart) {
                messageBean.setPrompt("Someone said Start, game has started.");
                sendToAll(messageBean);
                gameContextBean.setSomeoneSaidStart(true);
                if(!getGame().isTrial()) {gameContextBean.setCurrentTimerPosition(1);}
                gameContextBean.setFirstDeckHolder("null");
                gameContextBean.setSecondDeckHolder("null");
                gameContextBean.setThirdDeckHolder("null");
                initializeLastPlacedComponents(gameContextBean);
                try {
                    game.getFlightBoard().getTimer().start();
                } catch (StillRunningTimerException e) {
                    throw new IllegalStateException("Forbidden state");
                }
            } else {
                messageBean.setPrompt("Someone already said 'Start'");
                send(messageBean);
                return;
            }
        }
        transitionAllPlayers(); //da modificare opportunamente
    }

    private void ChooseRocketCommand(InputMessage inputMessage) {
        RocketColor rocketColor = null;
        try {
            rocketColor = RocketColor.valueOf(inputMessage.getAttributesMap().get("color"));
        } catch (IllegalArgumentException e) {
            MessageBean messageBean = new MessageBean(getPlayer());
            messageBean.setPrompt("This rocket color does not exist, try again");
            send(messageBean);
            return;
        }
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getRemainingRocketColor().contains(rocketColor)) {
                gameContextBean.getRemainingRocketColor().remove(rocketColor);
                Player player = getPlayer();
                player.setRocketColor(rocketColor);
                MessageBean messageBean = new MessageBean(getPlayer());
                messageBean.setPrompt("You have selected rocket color :" + rocketColor.toString());
                messageBean.setChoosenRocketColor(rocketColor);
                messageBean.setGameContextBean(gameContextBean);
                send(messageBean);
                clearCommandMap();
            } else {
                MessageBean messageBean = new MessageBean(getPlayer());
                messageBean.setPrompt("This rocket has already been taken, try again");
                send(messageBean);
                return;
            }
        }
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        MessageBean messageBean = new MessageBean(getPlayer());
        grantCommand("START", this::StartGameCommand);
        messageBean.addCommand("START");
        messageBean.setPrompt("Say 'START' to start the game");
        send(messageBean);
    }

    private void initializeLastPlacedComponents(GameContextBean gameContextBean) {
        for(String player : game.getPlayerNickList()){
            gameContextBean.addLastPlacedComponent(player, null);
        }
    }


}


