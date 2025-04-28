package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.general.EndState;
import it.polimi.ingsw.controller.playerController.playerstate.general.LostState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

import java.util.ArrayList;

public class EliminatingPlayerTurnHandler extends TurnHandler {

    private int registeredPlayers;
    private int startingPlayers;

    public EliminatingPlayerTurnHandler(GameController gameController) {
        super(gameController);
        registeredPlayers = 0;
    }

    @Override
    public void handleTurn() {

    }
    @Override
    public void start(){
        ArrayList<Player> playerToEliminate = new ArrayList<>();
        for (Player player : game.getPlayerList()) {
            if (game.lossCheck(player)) playerToEliminate.add(player);
        }
        for (Player player : playerToEliminate) {
            //SAREBBE MOLTO MEGLIO CHE L'ELIMINAZIONE DEL PLAYER VENISSE FATTA SEQUENZIALMENTE ALL'INTERNO DI QUESTO TURNHANDLER
            try {
                player.getLock().lock();
                PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                game.defeatPlayer(player);
                finiteStateMachine.transition(new LostState(game, finiteStateMachine));
            } finally {
                player.getLock().unlock();
            }
        }
        if(game.getPlayerList().size()<=1 || game.getFlightBoard().getGameDeck().isEmpty()){
            game.computeFinalScore();
            for(Player player : game.getPlayerList()){
                try{
                    player.getLock().lock();
                    PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                    finiteStateMachine.transition(new EndState(game, finiteStateMachine));
                }
                finally {
                    player.getLock().unlock();
                }
            }
            for(Player player : game.getDefeatedPlayersList()){
                try{
                    player.getLock().lock();
                    PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                    finiteStateMachine.transition(new EndState(game, finiteStateMachine));
                }
                finally {
                    player.getLock().unlock();
                }
            }
        }
    }
}
