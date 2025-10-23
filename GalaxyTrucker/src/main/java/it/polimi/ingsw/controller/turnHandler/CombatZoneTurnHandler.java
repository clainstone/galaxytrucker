package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Card.*;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles the turn during CombatZone Card
 */
public class CombatZoneTurnHandler extends TurnHandler {
    private static final Logger logger = LogManager.getLogger(CombatZoneTurnHandler.class);
    private int criterionIndex;
    private Criterion currentCriterion;
    private Penalty currentPenalty;
    private Player playerInTurn;
    private PlayerStateName playerState;
    private ArrayList<CannonFire> shotsList;
    private int shotIndex;
    private boolean diceRolled;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public CombatZoneTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
        criterionIndex = 0;

    }

    /**
     * This method progresses the game by updating the criterion and corresponding penalty
     * for the players. If the current criterion being processed is the last in the list,
     * it triggers the core functionality to check if the game should progress or end, or
     * change the context to extract a new card.
     * Otherwise, it updates the current criterion and penalty, then delegates the logic
     * execution based on the specific criterion type.
     */
    private void nextCriterionLogic() {
        criterionIndex++;
        playerInTurn = null;
        playerState = null;
        if (criterionIndex == game.getAttributeExtractorVisitor().getCriterionList().size()) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Combat zone"), messageBean);
            send(messageBean);


            //The last criterion has been reached, so the processing of this card has ended.
            coreFunction();
        } else {
            MessageBean messageBean = new MessageBean();

            //Updates the current criterion and penalty
            currentCriterion = game.getAttributeExtractorVisitor().getCriterionList().get(criterionIndex);
            currentPenalty = game.getAttributeExtractorVisitor().getPenaltyList().get(criterionIndex);

            registerEvent(LogUtils.get(EventType.CURRENT_CRITERION_COMBAT_ZONE, currentCriterion.toString()), messageBean);
            registerEvent(LogUtils.get(EventType.CURRENT_PENALTY_COMBAT_ZONE, currentPenalty.toString()), messageBean);
            send(messageBean);

            switch (currentCriterion) {
                case CREW -> crewCriterionLogic();
                case FIREPOWER -> firePowerCriterionLogic();
                case ENGINEPOWER -> enginePowerCriterionLogic();
            }
        }
    }

    /**
     * Handles the logic associated with progressing the penalty phase for the current player
     * based on the type of penalty. This method delegates the penalty-specific behavior to
     * individual methods corresponding to the penalty type
     */
    private void nextPenaltyLogic() {
        switch (currentPenalty.getType()) {
            case CREW -> applyCrewPenalty();
            case SHOTS -> applyShotsPenalty();
            case DAYS -> applyDaysPenalty();
            case GOODS -> applyGoodsPenalty();
        }
    }

    /**
     * Executes the logic associated with the criterion "CREW" during a game turn.
     * After determining the player, it progresses to handle the logic for the penalty phase
     * by invoking the nextPenaltyLogic method, which manages penalty-related actions based on their type.
     */
    private void crewCriterionLogic() {
        playerInTurn = lessMetricPlayer(Criterion.CREW);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.PLAYER_CRITERION_WINNER, currentCriterion), messageBean, playerInTurn.getNickname());
        send(messageBean);

        nextPenaltyLogic();
    }

    /**
     * Executes the logic associated with the "FIREPOWER" criterion
     */
    private void firePowerCriterionLogic() {
        String playerInTurnNick;
        if (playerInTurn == null) {

            //If the player in turn is null means that this is the start of the logic of this function
            playerInTurnNick = getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(playerInTurnNick);
        } else {
            playerInTurnNick = getNextPlayer(playerInTurn.getNickname());
            if (playerInTurnNick != null) playerInTurn = game.getPlayerByNickname(playerInTurnNick);
        }
        if (playerInTurnNick != null) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons"), messageBean, playerInTurn.getNickname());
            send(messageBean);


            //Sets the current player state to ACTIVATING_CANNONS
            playerState = PlayerStateName.ACTIVATING_CANNONS;
            //executes the transition
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        } else {
            MessageBean messageBean = new MessageBean();

            //means that the last player was reached

            //Updates the player in turn with who has less firepower
            playerInTurn = lessMetricPlayer(Criterion.FIREPOWER);

            registerEvent(LogUtils.get(EventType.PLAYER_CRITERION_WINNER, currentCriterion), messageBean, playerInTurn.getNickname());
            send(messageBean);
            //Steps forward to penalty apply
            nextPenaltyLogic();
        }
    }

    /**
     * Executes the logic associated with the "ENGINEPOWER" criterion
     */
    private void enginePowerCriterionLogic() {
        String playerInTurnNick;
        if (playerInTurn == null) {

            //If the player in turn is null means that this is the start of the logic of this function
            playerInTurnNick = getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(playerInTurnNick);
        } else {
            playerInTurnNick = getNextPlayer(playerInTurn.getNickname());
            if (playerInTurnNick != null) playerInTurn = game.getPlayerByNickname(playerInTurnNick);
        }
        if (playerInTurnNick != null) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate engines"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //Sets the current player state to ACTIVATING_ENGINES
            playerState = PlayerStateName.ACTIVATING_ENGINES;

            //executes the transition
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_ENGINES);
        } else {
            MessageBean messageBean = new MessageBean();

            //means that the last player was reached
            //Updates the player in turn with who has less engine power
            playerInTurn = lessMetricPlayer(Criterion.ENGINEPOWER);

            registerEvent(LogUtils.get(EventType.PLAYER_CRITERION_WINNER, currentCriterion), messageBean, playerInTurn.getNickname());

            //Steps forward to penalty apply
            nextPenaltyLogic();
        }
    }

    /**
     * Applies the penalty related to 'LOSTDAYS' penalty to the chosen player by the criterion logic
     */
    private void applyDaysPenalty() {
        //This should always be true
        if (currentPenalty.getLostItems().isPresent()) {
            int lostDays = currentPenalty.getLostItems().get();

            //Moves back the player on the flight route
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            //Sends an update to the client
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setFlightBoard(game.getFlightBoard());
            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //Pass to the next criterion
            nextCriterionLogic();
        } else {
            logger.error("Invalid behaviour");
            throw new RuntimeException("Invalid behaviour");
        }
    }

    /**
     * Applies the penalty related to 'CREW' penalty to the chosen player by the criterion logic
     */
    private void applyCrewPenalty() {

        //This is always true because of the switch in the caller function
        if (currentPenalty.getLostItems().isPresent()) {

            //Now "getLostItems" is referring to crew members
            int lostMembers = currentPenalty.getLostItems().get();


            //If the player doesn't have enough crew members, he loses by default: all his crew members are removed.
            if (playerInTurn.getShip().getNumOfCrewMembers() < lostMembers) {
                playerInTurn.setHasLost(true);
                playerInTurn.getShip().removeAllCrewMembers();
                //Sends an update to the client
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);

                registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "crew members", "so he removed all his crew members"), messageBean, playerInTurn.getNickname());

                messageBean.setPrompt(null);
                send(messageBean);
            } else {
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove crew members"), messageBean, playerInTurn.getNickname());
                send(messageBean);

                //If the player has enough crew members to remove
                playerState = PlayerStateName.REMOVING_CREW;
                playerInTurn.setCrewMembersToBeRemoved(lostMembers);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_CREW);
                return;
            }
        } else {
            logger.error("Error, crew members to be lost can't be null in this state");
        }
        nextCriterionLogic();
    }

    private void applyGoodsPenalty() {
        int lostGoods = currentPenalty.getLostItems().get();
        ArrayList<Goods> goodsSorted = playerInTurn.getShip().getGoodsSorted();
        ArrayList<Goods> mostValuableTruncated = goodsSorted.stream().limit(lostGoods).collect(Collectors.toCollection(ArrayList::new));

        if (goodsSorted.size() >= lostGoods) {

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove goods"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //He can choose what goods to remove
            playerInTurn.setMostValuableGoods(mostValuableTruncated);
            playerState = PlayerStateName.REMOVING_GOODS;
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_GOODS);
        } else {


            //Removes all goods from the ship
            playerInTurn.getShip().removeAllGoods();

            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "goods", "so he's going to remove all goods and batteries"), messageBean, playerInTurn.getNickname());
            int delta = lostGoods - goodsSorted.size();
            int numOfBatteries = playerInTurn.getShip().getNumOfBatteries();

            if (numOfBatteries < delta) {
                //Removes all batteries
                playerInTurn.getShip().removeAllBatteries();
                messageBean.setPlayer(playerInTurn);
                registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "batteries", "so he's going to remove all batteries"), messageBean, playerInTurn.getNickname());
                send(messageBean);
                nextCriterionLogic();
            } else {
                //He can choose what batteries to remove

                playerInTurn.setBatteryToBeRemoved(delta);
                messageBean.setPlayer(playerInTurn);
                playerState = PlayerStateName.REMOVING_BATTERIES;
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove batteries"), messageBean, playerInTurn.getNickname());
                send(messageBean);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_BATTERIES);
            }
        }
    }

    /**
     * Applies the penalty related to 'SHOTS' penalty to the chosen player by the criterion logic
     */
    private void applyShotsPenalty() {

        //Memorize shots
        if (shotsList == null) {
            shotsList = currentPenalty.getShotsList();
            shotIndex = 0;
        }

        while (shotIndex < shotsList.size()) {
            if (!diceRolled) {
                playerState = PlayerStateName.ROLL_DICE;
                diceRolled = true;
                rollDice(playerInTurn);
                return;
            } else {
                diceRolled = false;
                int result = game.getFlightBoard().getDiceValue();
                int coordinate = 0;

                //Gets the shots
                CannonFire currentCannonFire = shotsList.get(shotIndex);

                MessageBean newMessageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.CURRENT_SHOT, currentCannonFire.toString(), shotIndex + 1), newMessageBean);
                send(newMessageBean);

                //Gets the direction of the shot
                Direction direction = currentCannonFire.getDirection();

                //Need to convert the result of the dice(a coordinate x or y, depending on shot's direction)
                if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM))
                    coordinate = xConverter(result);
                else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT))
                    coordinate = yConverter(result);

                //Retrieves if the ship is hit
                Coordinates coordinates = playerInTurn.getShip().isHitShot(direction, coordinate);
                if (coordinates != null) {
                    MessageBean messageBean3 = new MessageBean(playerInTurn.getNickname());
                    registerEvent(LogUtils.get(EventType.BEEN_HIT, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())),
                            messageBean3, playerInTurn.getNickname());
                    send(messageBean3);


                    //If the shot is big, the component is always destroyed
                    if (currentCannonFire.getSize().equals(Size.BIG)) {
                        try {

                            //Updates the player
                            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                            removeDestroyedComponents(direction, coordinate, coordinates, "big shot", playerInTurn, messageBean);

                            registerEvent(LogUtils.get(EventType.DESTROYED_COMPONENT, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY()),
                                    "big shot", direction), messageBean, playerInTurn.getNickname());

                            send(messageBean);

                            if (playerInTurn.getShip().checkFragmentation()) {
                                MessageBean messageBean2 = new MessageBean();
                                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "fix his ship"), messageBean2, playerInTurn.getNickname());
                                send(messageBean2);

                                //The ship has been fragmented, so the player needs to remove tiles.
                                playerState = PlayerStateName.FLYING_SHIP_FIX;
                                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.FLYING_SHIP_FIX);
                                shotIndex++;
                                return;
                            }
                        } catch (EmptyCoordinatesException | InvalidIndexException | SolderedComponentException e) {
                            //Catch clause should be impossible due to checks that has been done before
                            logger.error("Invalid behaviour");
                            throw new RuntimeException("Invalid behaviour");
                        }
                    } else {
                        MessageBean messageBean4 = new MessageBean();
                        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate his shield"), messageBean4, playerInTurn.getNickname());
                        send(messageBean4);

                        //Saves in Player class info about the shots, so they can be retrieved by the corresponding player state
                        playerInTurn.setShotsDirection(direction);
                        playerInTurn.setShotsCoordinate(coordinate);

                        //Transitions to the state where he can activate shields
                        playerState = PlayerStateName.ACTIVATING_SHIELDS;
                        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_SHIELDS);
                        shotIndex++;
                        return;
                    }
                } else {
                    //The player is safe because the shot missed his ship
                    MessageBean messageBean = new MessageBean();
                    registerEvent(LogUtils.get(EventType.BEEN_MISSED, "shot"), messageBean, playerInTurn.getNickname());
                    send(messageBean);
                }
                shotIndex++;
            }

        }
        nextCriterionLogic();
    }

    /**
     * Determines the player with the lowest value for a specified metric as defined
     * by the provided criterion.
     *
     * @param criterion the criterion to evaluate the metric for each player
     * @return the player with the minimum value for the specified metric
     */
    private Player lessMetricPlayer(Criterion criterion) {
        Player winner = null;
        double min = Float.POSITIVE_INFINITY;

        Function<Player, Double> function = chooseMetric(criterion);

        for (Player player : game.getActivePlayerList()) {
            double currentPlayerMetric = function.apply(player);

            if (winner == null) {
                winner = player;
                min = currentPlayerMetric;
            } else {
                if (currentPlayerMetric < min) {
                    winner = player;
                    min = currentPlayerMetric;
                } else if (currentPlayerMetric == min) {
                    int winnerPos = game.getFlightBoard().getPlayerPosition(winner.getNickname());
                    int playerPos = game.getFlightBoard().getPlayerPosition(player.getNickname());
                    if (winnerPos > playerPos) {
                        winner = player;
                    }
                }
            }
        }
        return winner;
    }

    /**
     * Determines the function to be used for evaluating a specific metric of a player
     * based on the given game criterion.
     *
     * @param criterion the game criterion used to evaluate players' metrics
     * @return a function that maps a Player to a Double, representing the specified metric for evaluation
     */
    private Function<Player, Double> chooseMetric(Criterion criterion) {
        switch (criterion) {
            case CREW -> {
                return this::getNumOfCrewMembers;
            }
            case FIREPOWER -> {
                return this::calculateFirePower;
            }
            default -> {
                return this::calculateEnginePower;
            }
        }
    }

    private double getNumOfCrewMembers(Player player) {
        return player.getShip().getNumOfCrewMembers();
    }

    private double calculateFirePower(Player player) {
        return player.getShip().calculateFirePower();
    }

    private double calculateEnginePower(Player player) {
        return player.getShip().calculateEnginePower();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * It first updates local player references, then delegates
     * to the appropriate handler method based on the player's current state.
     */
    @Override
    protected void handle() {
        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        switch (playerState) {
            case FLYING_SHIP_FIX, ACTIVATING_SHIELDS, ROLL_DICE -> applyShotsPenalty();
            case ACTIVATING_ENGINES -> enginePowerCriterionLogic();
            case ACTIVATING_CANNONS -> firePowerCriterionLogic();
            case REMOVING_GOODS, REMOVING_BATTERIES, REMOVING_CREW -> nextCriterionLogic();
        }
    }

    /**
     * decreases criterioIndex by one and then executes the Card's logic {@link #nextCriterionLogic()}.
     */
    @Override
    public void start() {

        //Will be incremented when the current criterion is processed
        criterionIndex = -1;

        //Starts processing card logic
        nextCriterionLogic();
    }
}
