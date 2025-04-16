package it.polimi.ingsw.model.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

import java.util.concurrent.BrokenBarrierException;

/**
 * Represents the first state that is assigned to PlayerFiniteStateMachine
 */
@JsonIgnoreProperties(value = {"game", "playerFiniteStateMachine", "modelStateBean"})
public class StartPlayerState extends PlayerState {

    public StartPlayerState() {
    }

    /**
     * Class constructor
     *
     * @param game                     reference to current game
     * @param playerFiniteStateMachine reference to playerFiniteStateMachine
     */
    public StartPlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("START_STATE");
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        messageBean.setPrompt("The game has been initialized");
        messageBean.setGame(getGame());
        send(messageBean);
        transition();
    }

    public void transition() {
        getPlayerFiniteStateMachine().transition(new ChoosingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }
}
