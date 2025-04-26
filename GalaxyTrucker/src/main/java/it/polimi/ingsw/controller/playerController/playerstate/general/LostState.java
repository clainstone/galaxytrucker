package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

import java.util.concurrent.Phaser;

public class LostState extends PlayerState {

    public LostState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine){
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("LOST_STATE", messageBean);
        eliminatePlayer();
        getTurnHandler().handleTurn();
    //qualunque comando invia il player non puó fare niente, possibile override di acceptMessage() per inviare un messaggio di errore personalizzato
    }

    private void eliminatePlayer(){
        game.defeatPlayer(getPlayer());
    }

}
