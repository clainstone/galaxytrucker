package it.polimi.ingsw.controller.playerController.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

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
        //playerFiniteStateMachine.getPhaser().arriveAndAwaitAdvance();
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setPrompt("The game has been initialized");
        messageBean.setGame(getGame());
        send(messageBean);
        transition();
    }

    public void transition() {
        getPlayerFiniteStateMachine().transition(new ChoosingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }
}
