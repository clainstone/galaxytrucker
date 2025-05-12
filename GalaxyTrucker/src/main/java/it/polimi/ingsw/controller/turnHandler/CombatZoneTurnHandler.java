package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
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

        criterionIndex = 0;
        //Gets the first criterion from the criterion list in the attributes extractor
        currentCriterion = game.getAttributeExtractorVisitor().getCriterionList().get(criterionIndex);
        currentPenalty = game.getAttributeExtractorVisitor().getPenaltyList().get(criterionIndex);

        //Starts processing card logic
        nextCriterionLogic();
    }


    private void nextCriterionLogic() {
        criterionIndex++;
        if (criterionIndex == game.getAttributeExtractorVisitor().getCriterionList().size()) {

            //The last criterion was the last in the list, so the processing of this card has ended
            coreFunction();
        } else {

            //Updates the current criterion and penalty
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
        //This should always be true
        if (currentPenalty.getLostItems().isEmpty()) {
            int lostDays = currentPenalty.getLostItems().get();

            //Moves back the player on the flight route
            game.getFlightRoute().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            //Sends an update to the client
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPrompt("You have lost " + lostDays + " days");
            send(messageBean);

            //Pass to the next criterion
            nextCriterionLogic();
        }
    }

    private void applyCrewPenalty() {

        //This is always false because of the switch in the caller function
        if (currentPenalty.getLostItems().isEmpty()) {
            logger.error("Error, crew members to be lost can't be null in this state");
        } else {

            //Now "getLostItems" is referring to crew members
            int lostMembers = currentPenalty.getLostItems().get();

            /*
            - If the player doesn't have enough crew members, he loses by default
            - If the player has the same numbers of humans as those to remove, he loses by default
             */
            if (playerInTurn.getShip().getCrewMembers() <= lostMembers) {
                playerInTurn.setHasLost(true);

                //Sends an update to the client
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setPrompt("You have lost because you don't have enough crew members");
                send(messageBean);

                //Pass to the next criterion
                nextCriterionLogic();
            } else {

                //If the player has enough crew members to remove
                playerState = PlayerStateName.REMOVING_CREW;
                gameController.getPlayerFiniteStateMachine(playerInTurn);
            }
        }
    }

    private void applyShotsPenalty() {

        //Memorize shots
        shotsList = currentPenalty.getShotsList();
        shotIndex = 0;
        Dice dice = game.getFlightBoard().getDice();
        dice.rollDice();
        int result = dice.getCurrValue();
        for (shotIndex = 0; shotIndex < shotsList.size(); shotIndex++) {
            int coordinate = 0;

            //Gets the shots
            CannonFire currentCannonFire = shotsList.get(shotIndex);

            //Gets the direction of the shot
            Direction direction = currentCannonFire.getDirection();

            //Need to convert the result of the dice(a coordinate x or y, depending on shot's direction)
            if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM)) coordinate = xConverter(result);
            else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT)) coordinate = yConverter(result);

            //Retrieves if the ship is hit
            Coordinates coordinates = playerInTurn.getShip().isHitShot(direction, coordinate);
            if (coordinates != null) {

                //If the shot is big, the component is always destroyed
                if(currentCannonFire.getSize().equals(Size.BIG)){
                    try {

                        //Unsolder the component, so it can be removed
                        ShipComponent destroyed = playerInTurn.getShip().getComponentAt(coordinates);
                        destroyed.setIsSoldered(false);

                        //Removes the component at that coordinate
                        playerInTurn.getShip().removeComponentAt(coordinates);

                        playerState

                        //Catch clause should be impossible due to checks that has been done before
                    } catch (EmptyCoordinatesException | InvalidIndexException | SolderedComponentException e) {
                        logger.error("Invalid behaviour");
                    }
                }
                else{
                 //If the shot is small the player can choose to activate a shield

                }
            } else {
                //The player is safe because the shot missed his ship
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPrompt("Shots from the" + direction + "missed your ship");
                send(messageBean);
            }
        }

    }


    /**
     * Determines the player with the fewest crew members on their ship.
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
