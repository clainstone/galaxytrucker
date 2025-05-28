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

/**
 * Handle turns during the building phase of the game..
 */
public class BuildingTurnHandler extends TurnHandler {

    private static Logger logger = LogManager.getLogger(BuildingTurnHandler.class);

    public BuildingTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);

        //Players that have called the handle method, this can be reset.
        registeredPlayers = 0;
    }

    @Override
    protected void handle() {
        registeredPlayers++;
        if (registeredPlayers == startingPlayers) {

            //If every player called the handle method, a card needs to be drawn.
            coreFunction();
        }
    }

    @Override
    public void start() {
        GameContextBean gameContextBean = gameController.getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean();

        if (!game.getIsTrial()) {


            synchronized (gameContextBean) {

                //Timer position starts from zero and increase every time it is started.
                gameContextBean.setCurrentTimerPosition(0);

                //Sets the default deck holder for every small deck in the game
                gameContextBean.setFirstDeckHolder(null);
                gameContextBean.setSecondDeckHolder(null);
                gameContextBean.setThirdDeckHolder(null);
            }
        }
        try {

            //Starts the local timer for every client
            if (!game.getIsTrial()) {
                messageBean.setTriggerTimer(true);
            }

            //Starts the timer of the building phase.
            if (!game.getIsTrial()) gameController.getBuildingTimer().start();
            ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());


            registerEvent("The building phase has started. ", messageBean);
            send(messageBean);
            //Moves every player in the empty hand state.
            for (Player player : activePlayers) {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            }
        } catch (StillRunningTimerException e) {
            logger.error("Can't start an already running timer.");
        }

    }
}
