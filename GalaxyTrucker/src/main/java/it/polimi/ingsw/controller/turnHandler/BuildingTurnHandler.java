package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.cards.DrawCardShuffleState;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class BuildingTurnHandler extends TurnHandler {

    private static Logger logger = LogManager.getLogger(BuildingTurnHandler.class);

    private int registeredPlayers;
    public BuildingTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        registeredPlayers=0;
        assemblingPhase=true;
        populatingPhase=false;
    }

    @Override
    public synchronized void handleTurn() {
        Game game = getGameController().getGame();
        Player firstPlayer;
        registeredPlayers++;
        if(registeredPlayers==startingPlayers){
            firstPlayer = game.getFlightRoute().getFirstPlayer();
            firstPlayer.getLock().lock();
            PlayerFiniteStateMachine finiteStateMachine = getGameController().getPlayerFiniteStateMachine(firstPlayer);
            //il prossimo turnHandler viene settato non appena la carta viene girata
            finiteStateMachine.transition(new DrawCardShuffleState(getGameController().getGame(), finiteStateMachine));
            firstPlayer.getLock().unlock();
        }
    }

    @Override
    protected void handle() {

    }

    @Override
    public void start(){
        GameContextBean gameContextBean = gameController.getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean();
        synchronized (gameContextBean) {

            //Timer position starts from zero and increase every time it is started.
            gameContextBean.setCurrentTimerPosition(0);
            gameContextBean.setFirstDeckHolder(null);
            gameContextBean.setSecondDeckHolder(null);
            gameContextBean.setThirdDeckHolder(null);
        }
        try {
            messageBean.setTriggerTimer(true);
            send(messageBean);
            gameController.getTimer().start();
        } catch (StillRunningTimerException e) {
            logger.error("Can't start an already running timer.");
        }
        ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());
        for (Player player : activePlayers) {
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            if (gameController.getGame().isTrial()) {
                finiteStateMachine.transition(PlayerStateName.EMPTY_HAND_TRIAL);
            } else finiteStateMachine.transition(PlayerStateName.EMPTY_HAND);
        }
    }
}
