package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class DrawCardState extends PlayerState {

    public DrawCardState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("DRAW_CARD");

        //da finire
    }
}
