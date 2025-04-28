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
    private int subscribedPlayers;
    private int playersThatHaveChosenPlanet;
    private Player playerInTurn;


    public PlanetCardTurnHandler(GameController gameController) {
        super(gameController);
        choosingPlanetPhase = true;
        movingGoodsPhase = false;
        playersThatHaveChosenPlanet = 0;
        initialPlayers = gameController.getGame().getPlayerList().size();
        subscribedPlayers = 0;
        Player firstPlayer = game.getFlightRoute().getFirstPlayer();
        PlayerFiniteStateMachine playerFiniteStateMachine = gameController.getPlayerFiniteStateMachine(firstPlayer);
        firstPlayer.getLock().lock();
        playerInTurn = firstPlayer;
        playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
        firstPlayer.getLock().unlock();
    }

    @Override
    public synchronized void handleTurn() {
        if (choosingPlanetPhase) {
            handleChoosingPlanetPhase();
        } else if (movingGoodsPhase) {

        }
    }

    private void handleChoosingPlanetPhase() {
        try {
            Player nextPlayer = getNextPlayerInFlightOrder(playerInTurn);
            nextPlayer.getLock().lock();
            playerInTurn = nextPlayer;
            PlayerFiniteStateMachine playerFiniteStateMachine = gameController.getPlayerFiniteStateMachine(playerInTurn);
            playerFiniteStateMachine.transition(new ChoosingPlanetState(game, playerFiniteStateMachine));
            nextPlayer.getLock().unlock();
        } catch (IndexOutOfBoundsException e) {
            int lostDays = game.getAttributeExtractorVisitor().getLostDays();
            for (Player player : game.getFlightRoute().getReversedPlayersOrderList()) {
                MessageBean messageBean = new MessageBean(player);
                game.getFlightRoute().addPlayerPos(player, -lostDays);
                messageBean.setGame(game);
                messageBean.setPrompt("You moved back of" + lostDays + " days");
                send(messageBean);
            }
            choosingPlanetPhase = false;
            movingGoodsPhase = true;
            //e se nessuno ha scelto un pianeta?
            for (Player player : game.getPlayerList()) {
                if (player.getChosenPlanet() != null) {
                    playersThatHaveChosenPlanet++;
                    player.getLock().lock();
                    PlayerFiniteStateMachine finiteStateMachine = gameController.getPlayerFiniteStateMachine(player);
                    finiteStateMachine.transition(new MovingGoodsState(game, finiteStateMachine));
                    player.getLock().unlock();
                }
            }
            if(playersThatHaveChosenPlanet == 0) handleMovingGoodsPhase();
            return;
        }
    }

    private void handleMovingGoodsPhase() {

    }
}
