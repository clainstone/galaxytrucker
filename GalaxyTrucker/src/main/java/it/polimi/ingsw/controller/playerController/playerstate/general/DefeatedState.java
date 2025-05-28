package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

public class DefeatedState extends PlayerState {

    public DefeatedState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);


    //qualunque comando invia il player non puó fare niente, possibile override di acceptMessage() per inviare un messaggio di errore personalizzato
    }

    @Override
    protected void initializeCommands() {
        super.initializeCommands();
    }

    @Override
    protected void automaticAction() {

    }
}
