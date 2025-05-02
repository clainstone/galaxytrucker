package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.ChoosingPlanetState;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.MovingGoodsState;
import it.polimi.ingsw.model.Player.Player;

public class PlanetCardTurnHandler extends TurnHandler {

    private boolean choosingPlanetPhase;
    private boolean movingGoodsPhase;
    private int initialPlayers;
    private int registeredPlayers;
    private int playersThatHaveChosenPlanet;
    private Player playerInTurn;


    public PlanetCardTurnHandler(GameController gameController) {
        super(gameController);
        choosingPlanetPhase = true;
        movingGoodsPhase = false;
        playersThatHaveChosenPlanet = 0;
        initialPlayers = gameController.getGame().getActivePlayerList().size();
        registeredPlayers = 0;

    }

    @Override
    public synchronized void handleTurn() {
        if (choosingPlanetPhase) {
            handleChoosingPlanetPhase();
        } else if (movingGoodsPhase) {
            handleMovingGoodsPhase();
        }
    }
    @Override
    public void start(){
        Player firstPlayer = game.getFlightRoute().getFirstPlayer();
        PlayerFiniteStateMachine playerFiniteStateMachine = gameController.getPlayerFiniteStateMachine(firstPlayer);
        try {
            firstPlayer.getLock().lock();
            playerInTurn = firstPlayer;
            playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
        }
        finally {
            firstPlayer.getLock().unlock();
        }
    }

    private void handleChoosingPlanetPhase() {
        Player nextPlayer;
        try {
            nextPlayer = getNextPlayerInFlightOrder(playerInTurn);
            try {
                nextPlayer.getLock().lock();
                playerInTurn = nextPlayer;
                PlayerFiniteStateMachine playerFiniteStateMachine = gameController.getPlayerFiniteStateMachine(playerInTurn);
                playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
            }
            finally {
                nextPlayer.getLock().unlock();
            }
        } catch (IndexOutOfBoundsException e) {
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            choosingPlanetPhase = false;
            movingGoodsPhase = true;
            for (Player player : game.getFlightRoute().getReversedPlayersOrderList()) {
                if (player.getChosenPlanet() != null) {
                    playersThatHaveChosenPlanet++;
                }
            }
            for (Player player : game.getFlightRoute().getReversedPlayersOrderList()) {
                if (player.getChosenPlanet() != null) {
                    MessageBean messageBean = new MessageBean(player);
                    game.getFlightRoute().addPlayerPos(player, -lostDays);
                    messageBean.setGame(game);
                    messageBean.setPrompt("You moved back of" + lostDays + " days");
                    send(messageBean);
                    try {
                        player.getLock().lock();
                        PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                        finiteStateMachine.transition(new MovingGoodsState(game, finiteStateMachine));
                    }
                    finally {
                        player.getLock().unlock();
                    }
                }
            }
            if (playersThatHaveChosenPlanet == 0) gameController.setTurnHandler(new EliminatingPlayerTurnHandler(gameController));
        }
    }

    private void handleMovingGoodsPhase() {
        registeredPlayers++;
        if(registeredPlayers == playersThatHaveChosenPlanet) {
            gameController.setTurnHandler(new EliminatingPlayerTurnHandler(gameController));
        }
    }
}
