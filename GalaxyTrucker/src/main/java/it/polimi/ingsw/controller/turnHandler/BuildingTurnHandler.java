package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

/**
 * Handle turns during the building phase of the game.
 */
public class BuildingTurnHandler extends TurnHandler {

    private static final Logger logger = LogManager.getLogger(BuildingTurnHandler.class);

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public BuildingTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);

        //Players that have called the handle method, this can be reset.
        registeredPlayers = 0;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * adds a new RegisteredPlayers then if the registeredPlayers are the same number of startingPlayers the building phase is ended.
     * it means that everyone has built his own ship,
     * and it's now time to draw a new card.
     */
    @Override
    protected void handle() {
        registeredPlayers++;
        if (registeredPlayers == startingPlayers) {
            MessageBean messageBean = new MessageBean();

            registerEvent(LogUtils.get(EventType.PHASE_END, "Building phase"), messageBean);
            send(messageBean);

            //If every player called the handle method, a card needs to be drawn.
            coreFunction();
        }
    }

    /**
     * This method sets up and starts the building phase, including timer management,
     * deck initialization, and player state transitions. The behavior differs between regular
     * games and trial runs.
     */
    @Override
    public void start() {
        GameContextBean gameContextBean = gameController.getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean();
        if (!game.getIsTrial()) {
            //Timer position starts from zero and increase every time it is started.
            gameContextBean.setCurrentTimerPosition(1);
            //Sets the default deck holder for every small deck in the game
            gameContextBean.setFirstDeckHolder(null);
            gameContextBean.setSecondDeckHolder(null);
            gameContextBean.setThirdDeckHolder(null);
            messageBean.setGameContextBean(gameContextBean);
        }
        try {

            //Starts the local timer for every client
            if (!game.getIsTrial()) {
                messageBean.setTriggerTimer(true);
            }

            //Starts the timer of the building phase.
            if (!game.getIsTrial()) {
                gameController.getBuildingTimer().start();
                registerEvent(LogUtils.get(EventType.TIMER_START_SYSTEM), messageBean);
            }
            ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());


            registerEvent(LogUtils.get(EventType.PHASE_START, "Building phase"), messageBean);
            send(messageBean);

            MessageBean newMessageBean = new MessageBean();

            //Moves every player in the empty hand state.
            for (Player player : activePlayers) {
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "build his ship"), newMessageBean, player.getNickname());
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.transition(PlayerStateName.EMPTY_HAND);
            }
            send(newMessageBean);
        } catch (StillRunningTimerException e) {
            logger.error("Can't start an already running timer.");
        }

    }
}
