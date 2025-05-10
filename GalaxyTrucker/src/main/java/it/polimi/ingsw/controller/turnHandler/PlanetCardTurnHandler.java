package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.ChoosingPlanetState;
import it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard.MovingGoodsState;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Player.Player;

import java.util.ArrayList;
import java.util.HashMap;

public class PlanetCardTurnHandler extends TurnHandler {

    private boolean choosingPlanetPhase;
    private boolean movingGoodsPhase;
    private int playerThatChosenPlanet;


    public PlanetCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        choosingPlanetPhase = true;
        movingGoodsPhase = false;
        registeredPlayers = 0;
        playerThatChosenPlanet = 0;
    }


    @Override
    protected void handle() {
        if (choosingPlanetPhase) handleChoosingPlanetPhase();
        else handleMovingGoodsPhase();
    }

    @Override
    public void start() {
        cleanupPlanetInfos();
        String firstPlayerNick = game.getFlightRoute().getFirstPlayer();
        currentPlayerName = firstPlayerNick;
        Player player = game.getPlayerByNickname(firstPlayerNick);
        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.CHOOSING_PLANET);
    }

    /**
     * Cleans up planet-related information for all active players in the game.
     * This method iterates through the list of active players and resets their
     * selected planet and temporary goods to null, ensuring no residual data
     * carries over between game phases.
     */
    private void cleanupPlanetInfos() {
        GameContextBean gameContextBean = game.getGameContextBean();
        ArrayList<Planet> planetList = game.getAttributeExtractorVisitor().getPlanetList();
        ArrayList<Player> players = game.getActivePlayerList();
        for (Player p : players) {
            p.setPlanetChosen(null);
            p.setTemporaryGoods(null);
        }
        synchronized (gameContextBean) {
            HashMap<Integer, Planet> remainingPlanet = new HashMap<>();
            int i = 0;
            for (Planet planet : planetList) {
                remainingPlanet.put(i, planet);
                i++;
            }
            gameContextBean.setRemainingPlanet(remainingPlanet);
        }
    }

    private void handleChoosingPlanetPhase() {
        String nextPlayerName = game.getFlightRoute().getNextPlayer(currentPlayerName);
        if (nextPlayerName != null) {
            currentPlayerName = nextPlayerName;
            Player nextPlayer = game.getPlayerByNickname(nextPlayerName);
            gameController.getPlayerFiniteStateMachine(nextPlayer).transition(PlayerStateName.CHOOSING_PLANET);
        } else {
            choosingPlanetPhase = false;
            movingGoodsPhase = true;
            registeredPlayers = 0;
            ArrayList<Player> players = new ArrayList<>(game.getActivePlayerList());
            for (Player p : players) {
                if (p.getChosenPlanet() != null) {
                    playerThatChosenPlanet++;
                    gameController.getPlayerFiniteStateMachine(p).transition(PlayerStateName.MOVING_GOODS);
                }
            }
        }
    }

    private void handleMovingGoodsPhase() {
        registeredPlayers++;
        if (registeredPlayers == playerThatChosenPlanet) {
            coreFunction();
        }
    }


}
