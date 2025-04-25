package it.polimi.ingsw.controller.playerController.playerstate.general;

import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;

import java.util.concurrent.Phaser;

public class LostState extends PlayerState {

    public LostState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine){
        super(game, playerFiniteStateMachine);
        setName("LOST_STATE");
        new Thread(()->{
            Phaser phaser = playerFiniteStateMachine.getPhaser();
            phaser.arriveAndAwaitAdvance();
            eliminatePlayer(); //during this phase is the only thread modifying things
            phaser.arriveAndDeregister();
        }).start();
    //qualunque comando invia il player non puó fare niente, possibile override di acceptMessage() per inviare un messaggio di errore personalizzato
    }

    private void eliminatePlayer(){
        game.defeatPlayer(getPlayer());
    }
}
