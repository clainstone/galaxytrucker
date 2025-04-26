package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.ChoosingPlanetState;
import it.polimi.ingsw.model.Player.Player;

public class PlanetCardTurnHandler extends TurnHandler {

    private boolean choosingPlanetPhase;
    private boolean movingGoodsPhase;
    private int initialPlayers;
    private int subscribedPlayers;


    public PlanetCardTurnHandler(GameController gameController) {
        super(gameController);
        choosingPlanetPhase = true;
        movingGoodsPhase = false;
        initialPlayers = gameController.getGame().getPlayerList().size();
        subscribedPlayers = 0;
        Player firstPlayer = game.getFlightRoute().getFirstPlayer();
        PlayerFiniteStateMachine playerFiniteStateMachine = gameController.getPlayerFiniteStateMachine(firstPlayer);
        firstPlayer.getLock().lock();
        playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
    }

    @Override
    public synchronized void handleTurn() {
        if (choosingPlanetPhase) {
        } else if (movingGoodsPhase) {
        }
    }
}
