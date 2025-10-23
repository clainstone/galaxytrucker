package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * handles the turn during ChoosingRocketTurn.
 */
public class ChoosingRocketTurnHandler extends TurnHandler {

    private boolean choosingRocketPhase;
    private boolean startPhase;
    private int choosingRocketRegisteredPlayers;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public ChoosingRocketTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        choosingRocketPhase = true;
        startPhase = false;
        choosingRocketRegisteredPlayers = 0;
    }

    /**
     * Handles the start of the game
     */
    private void handleStartPhase() {
        turnHandlerContainer.setTurnHandler(new BuildingTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Handles the phase in which players are choosing their rockets during the game.
     * This method tracks the progress of players completing the rocket selection phase.
     */
    private void handleChoosingRocketPhase() {
        choosingRocketRegisteredPlayers++;
        if (choosingRocketRegisteredPlayers == game.getActivePlayerList().size()) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.PHASE_END, "Rocket selection phase"), messageBean);


            ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());
            for (Player player : activePlayers) {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.transition(PlayerStateName.START);
            }
            choosingRocketPhase = false;
            startPhase = true;
        }
    }

    /**
     * sets the SomeoneSaidStart attribute to false.
     */
    private void setSomeoneSaidStart() {
        GameContextBean gameContextBean = game.getGameContextBean();

        gameContextBean.setSomeoneSaidStart(false);

    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * if the player's state is Choosing a rocket, it calls {@link #handleChoosingRocketPhase()}, otherwise it sets the StartPhase {@link #handleStartPhase()}.
     */
    @Override
    protected void handle() {
        if (choosingRocketPhase) handleChoosingRocketPhase();
        else handleStartPhase();
    }

    /**
     * sets the Rocket selection Phase and sends the update message to the players.
     */
    @Override
    public void start() {
        setSomeoneSaidStart();
        MessageBean messageBean = new MessageBean();
        messageBean.setGameContextBean(game.getGameContextBean());
        registerEvent(LogUtils.get(EventType.PHASE_START, "Rocket selection phase"), messageBean);
        send(messageBean);
    }
}
