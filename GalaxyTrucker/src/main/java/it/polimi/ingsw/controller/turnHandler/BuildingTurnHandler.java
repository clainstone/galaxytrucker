package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.Player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class BuildingTurnHandler extends TurnHandler {

    private static Logger logger = LogManager.getLogger(BuildingTurnHandler.class);

    public BuildingTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        registeredPlayers=0;
    }

    @Override
    protected void handle() {
        registeredPlayers++;
        if(registeredPlayers==startingPlayers){
            coreFunction();
        }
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
            ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());
            for (Player player : activePlayers) {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                if (gameController.getGame().isTrial()) {
                    finiteStateMachine.transition(PlayerStateName.EMPTY_HAND_TRIAL);
                } else finiteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            }
        } catch (StillRunningTimerException e) {
            logger.error("Can't start an already running timer.");
        }

    }
}
