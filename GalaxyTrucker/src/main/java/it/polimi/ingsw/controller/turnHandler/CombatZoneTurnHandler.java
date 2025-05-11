package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Criterion;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Penalty;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class CombatZoneTurnHandler extends TurnHandler {
    private int criterionIndex;
    private Criterion currentCriterion;
    private Penalty currentPenalty;
    private CombatZonePhase currentPhase;

    private Player playerInTurn;
    private PlayerStateName playerState;

    private ArrayList<CannonFire> shotsList;
    private int shotIndex;

    private static Logger logger = LogManager.getLogger(LobbyController.class);

    public CombatZoneTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        criterionIndex = 0;
        currentPhase = CombatZonePhase.FIND_TARGET_PLAYER;
    }

    @Override
    protected void handle() {

    }

    @Override
    public void start() {
        Criterion firstCriterion = game.getAttributeExtractorVisitor().getCriterionList().get(0);
        synchronized (game.getGameContextBean()) {
            game.getGameContextBean().setCurrentCriterion(firstCriterion);
        }
        currentCriterion = firstCriterion;
        currentPenalty = game.getAttributeExtractorVisitor().getPenaltyList().get(criterionIndex);

        MessageBean messageBean = new MessageBean();
        messageBean.setGameContextBean(game.getGameContextBean());

    }


    private void nextCriterionLogic() {
        criterionIndex++;
        if (criterionIndex == game.getAttributeExtractorVisitor().getCriterionList().size()) {
            coreFunction();
        } else {
            currentCriterion = game.getAttributeExtractorVisitor().getCriterionList().get(criterionIndex);
            currentPenalty = game.getAttributeExtractorVisitor().getPenaltyList().get(criterionIndex);
            switch (currentCriterion) {
                case CREW -> crewCriterionLogic();
                case FIREPOWER -> firePowerCriterionLogic();
                case ENGINEPOWER -> enginePowerCriterionLogic();
            }
        }
    }

    private void crewCriterionLogic() {
        playerInTurn = lessCrewPlayer();
        switch (currentPenalty.getType()) {
            case CREW -> applyCrewPenalty();
            case SHOTS -> applyShotsPenalty();
            case DAYS -> applyDaysPenalty();
        }
    }

    private void firePowerCriterionLogic() {

    }

    private void enginePowerCriterionLogic() {

    }

    private void applyDaysPenalty() {
        int lostDays = game.getAttributeExtractorVisitor().getLostDays();
        game.getFlightRoute().addPlayerPos(playerInTurn.getNickname(), -lostDays);
        MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
        messageBean.setFlightBoard(game.getFlightBoard());
        messageBean.setPrompt("You have lost " + lostDays + " days");
        send(messageBean);
        nextCriterionLogic();
    }

    private void applyCrewPenalty() {
        if (currentPenalty.getLostItems().isEmpty()) {
            logger.error("Error, crew members to be lost can't be null in this state");
        } else {
            int lostMembers = currentPenalty.getLostItems().get();
            if (playerInTurn.getShip().getCrewMembers() <= lostMembers) {
                playerInTurn.setHasLost(true);
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setPrompt("You have lost because you don't have enough crew members");
                send(messageBean);
                nextCriterionLogic();
            } else {
                playerState = PlayerStateName.REMOVING_CREW;
                gameController.getPlayerFiniteStateMachine(playerInTurn);
            }
        }
    }

    private void applyShotsPenalty() {
        shotsList = currentPenalty.getShotsList();
        shotIndex = 0;
        Dice dice = game.getFlightBoard().getDice();
        dice.rollDice();
        int result = dice.getCurrValue();
        for(shotIndex = 0; shotIndex < shotsList.size(); shotIndex++) {
            int coordinate=0;
            CannonFire currentCannonFire = shotsList.get(shotIndex);
            Direction direction = currentCannonFire.getDirection();
            if(direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM)) coordinate = xConverter(result);
            else if(direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT)) coordinate = yConverter(result);
            Coordinates coordinates = playerInTurn.getShip().isHitShot(direction, coordinate);
            if(coordinates != null) {

            }
            else{
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPrompt("Shots from the" + direction + "missed your ship");
                send(messageBean);
            }
        }

    }


    /**
     * Determines the player with the fewest crew members on their ship.
     *
     * @return the player with the fewest crew members.
     */
    private Player lessCrewPlayer() {
        Player winner = null;
        float minHumans = Float.POSITIVE_INFINITY;

        for (Player player : game.getActivePlayerList()) {
            if (winner == null) {
                winner = player;
                minHumans = player.getShip().getNumOfCrewMembers();
            } else {
                if (player.getShip().getNumOfCrewMembers() < minHumans) {
                    winner = player;
                    minHumans = player.getShip().getNumOfCrewMembers();
                } else if (player.getShip().getNumOfCrewMembers() == minHumans) {
                    int winnerPos = game.getFlightRoute().getPlayerPosition(winner.getNickname());
                    int playerPos = game.getFlightRoute().getPlayerPosition(player.getNickname());
                    if (winnerPos < playerPos) {
                        winner = player;
                    }
                }
            }
        }
        return winner;
    }


    private enum CombatZonePhase {
        FIND_TARGET_PLAYER,
        APPLYING
    }
}
