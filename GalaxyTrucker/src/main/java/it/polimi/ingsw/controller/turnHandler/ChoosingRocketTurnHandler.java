package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandState;
import it.polimi.ingsw.controller.playerController.playerstate.building.EmptyHandTrialState;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.RocketColor;

import java.util.ArrayList;

public class ChoosingRocketTurnHandler extends TurnHandler {

    private boolean choosingRocketPhase;
    private boolean startPhase;
    private int choosingRocketRegisteredPlayers;

    public ChoosingRocketTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        choosingRocketPhase = true;
        startPhase = false;
        choosingRocketRegisteredPlayers = 0;
    }

    @Override
    protected void handle() {
        if(choosingRocketPhase) handleChoosingRocketPhase();
        else handleStartPhase();
    }

    @Override
    public void start(){
        addRocketColors();
        setSomeoneSaidStart();
        MessageBean messageBean = new MessageBean();
        messageBean.setGameContextBean(game.getGameContextBean());
        send(messageBean);
    }

    /**
     * Handles the start the game
     */
    private void handleStartPhase() {
        ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());
        for (Player player : activePlayers) {
            PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
            if (gameController.getGame().isTrial()) {
                finiteStateMachine.transition(PlayerStateName.EMPTY_HAND_TRIAL);
            } else finiteStateMachine.transition(PlayerStateName.EMPTY_HAND);
        }
        turnHandlerContainer.setTurnHandler(new BuildingTurnHandler(gameController, turnHandlerContainer));
    }

    /**
     * Handles the phase in which players are choosing their rockets during the game.
     * This method tracks the progress of players completing the rocket selection phase.
     */
    private void handleChoosingRocketPhase() {
        choosingRocketRegisteredPlayers++;
        if (choosingRocketRegisteredPlayers == game.getNumOfPlayers()) {
            ArrayList<Player> activePlayers = new ArrayList<>(game.getActivePlayerList());
            for (Player player : activePlayers) {
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                finiteStateMachine.transition(PlayerStateName.START);
            }
            choosingRocketPhase = false;
            startPhase = true;
        } else return;
    }

    /**
     * Initializes the list of rocket colors available in the game
     */
    private void addRocketColors() {
        GameContextBean gameContextBean = game.getGameContextBean();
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
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (gameContextBean) {
            gameContextBean.setSomeoneSaidStart(false);
        }
    }





}
