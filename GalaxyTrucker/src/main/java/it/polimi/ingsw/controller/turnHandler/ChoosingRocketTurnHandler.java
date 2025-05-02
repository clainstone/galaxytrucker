package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandStateTrial;
import it.polimi.ingsw.controller.playerController.playerstate.start.StartPlayerState;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;

import java.util.ArrayList;

public class ChoosingRocketTurnHandler extends TurnHandler {

    private boolean choosingRocketPhase;
    private boolean startPhase;
    private int choosingRocketRegisteredPlayers;

    public ChoosingRocketTurnHandler(GameController gameController) {
        super(gameController);
        choosingRocketPhase = true;
        startPhase = false;
        choosingRocketRegisteredPlayers = 0;
    }

    @Override
    public synchronized void handleTurn() {
        if (choosingRocketPhase) handleChoosingRocketPhase();
        else handleStartPhase();
    }
    @Override
    public void start(){
        addRocketColors();
        setSomeoneSaidStart();
    }

    private void handleStartPhase() {
        GameController gameController = getGameController();
        gameController.setTurnHandler(new BuildingTurnHandler(gameController));
        for (Player player : getGameController().getGame().getActivePlayerList()) {
            player.getLock().lock();
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            if (gameController.getGame().isTrial()) {
                finiteStateMachine.transition(new EmptyHandStateTrial(game, finiteStateMachine));
            } else finiteStateMachine.transition(new EmptyHandState(game, finiteStateMachine));
            player.getLock().unlock();
        }
    }
    //in generale, prima cambia il turnHandler, poi si effettuano le transizioni per tutti i player
    private void handleChoosingRocketPhase() {
        choosingRocketRegisteredPlayers++;
        if (choosingRocketRegisteredPlayers == getGameController().getGame().getActivePlayerList().size()) {
            for (Player player : getGameController().getGame().getActivePlayerList()) {
                player.getLock().lock();
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.transition(new StartPlayerState(game, finiteStateMachine));
                player.getLock().unlock();
            }
            choosingRocketPhase = false;
            startPhase = true;
        } else return;
    }

    private void addRocketColors() {
        GameContextBean gameContextBean = getGameController().getGame().getGameContextBean();
        synchronized (gameContextBean) {
            ArrayList<RocketColor> rocketColors = new ArrayList<>();
            rocketColors.add(RocketColor.BLUE);
            rocketColors.add(RocketColor.RED);
            rocketColors.add(RocketColor.YELLOW);
            rocketColors.add(RocketColor.GREEN);
            gameContextBean.setRemainingRocketColor(rocketColors);
        }
    }

    private void setSomeoneSaidStart() {
        GameContextBean gameContextBean = getGameController().getGame().getGameContextBean();
        synchronized (gameContextBean) {
            gameContextBean.setSomeoneSaidStart(false);
        }
    }



}
