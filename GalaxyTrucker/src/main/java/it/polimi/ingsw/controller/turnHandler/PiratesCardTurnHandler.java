package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.model.Card.CannonFire;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Card.Size;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * handles the turn during PiratesCard
 */
public class PiratesCardTurnHandler extends TurnHandler {
    private static final Logger logger = LogManager.getLogger(PiratesCardTurnHandler.class);
    private int shotIndex;
    private ArrayList<CannonFire> shotList;
    private int gainedCredits;
    private int requiredCannonStrength;
    private ArrayList<Player> losers;
    private Player playerInTurn;
    private PiratesCardPhase piratesCardPhase;
    private int lostDays;
    private int activatingPlayers;
    private int registeredPlayers;


    private boolean someoneAcceptingReward;
    private boolean diceNeedToBeRolled;
    private boolean diceJustRolled;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public PiratesCardTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    /**
     * if the player accept  the rewards the player in turn gains credits and lose flight days.
     */
    private void rewardAcceptance() {
        if (playerInTurn.getAcceptedReward()) {

            playerInTurn.addCredits(gainedCredits);
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPlayer(playerInTurn);

            registerEvent(LogUtils.get(EventType.RECEIVING_CREDITS, gainedCredits), messageBean, playerInTurn.getNickname());
            registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());

            send(messageBean);
        }
        //Go to the phase where all losers will be hit by shots
        piratesCardPhase = PiratesCardPhase.FIRING;
        handleFiringPhase();
    }

    /**
     * Computes and evaluates the firepower of the player's ship in the current turn and determines the outcome
     * based on the comparison with the required cannon strength. The outcome can be a win, draw, or loss.
     */
    private void computeFirePower() {
        double firePower = playerInTurn.getShip().calculateFirePower();
        if (firePower > requiredCannonStrength) {
            //WON

            MessageBean messageBean1 = new MessageBean();
            registerEvent(LogUtils.get(EventType.WON_AGAINST_ENEMY, "pirates"), messageBean1, playerInTurn.getNickname());
            send(messageBean1);

            someoneAcceptingReward = true;

            //The player decides to accept the reward
            decideRewardAcceptance(playerInTurn);
            return;

        } else if (firePower == requiredCannonStrength) {
            //DRAW
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            registerEvent(LogUtils.get(EventType.DREW_AGAINST_ENEMY, "pirates"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //Go to the phase where all losers will be hit by shots
            handleCannonActivationPhase();
        } else {

            //Adds the player in turn to the list of losers
            losers.add(playerInTurn);
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            registerEvent(LogUtils.get(EventType.LOST_AGAINST_ENEMY, "pirates"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //Go to the phase where all losers will be hit by shots
            handleCannonActivationPhase();
        }
    }

    /**
     * Manages the cannon activation phase in the Pirates card turn. This phase involves iterating
     * through players in flight order and allowing each of them to activate their cannons
     */
    private void handleCannonActivationPhase() {
        String nextPlayer;

        //Finds the next player to be compared with the firepower of pirates
        if (playerInTurn == null) {
            nextPlayer = getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(nextPlayer);
        } else {
            nextPlayer = getNextPlayer(playerInTurn.getNickname());
            if (nextPlayer != null) playerInTurn = game.getPlayerByNickname(nextPlayer);
        }

        //If there are still player in flight order to compare with the firepower of pirates
        if (nextPlayer != null) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        }
        //If there are no more players in flight order to compare with the firepower of pirates
        else {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.PHASE_END, "Attacking phase of pirates card"), messageBean);

            //If every player has been compared with the firepower of pirates
            piratesCardPhase = PiratesCardPhase.FIRING;
            registerEvent(LogUtils.get(EventType.PHASE_START, "Firing phase of pirates card"), messageBean);
            send(messageBean);

            handleFiringPhase();
        }
    }

    /**
     * Manages the firing phase of the Pirates card turn. During this phase, cannon shots are processed
     * and penalties are applied to the players who have been defeated.
     */
    private void handleFiringPhase() {

        //Every player that has been defeated will be attacked by the list of cannon shots
        registeredPlayers = 0;
        activatingPlayers = 0;

        //If anyone has been defeated, the processing of this card ends
        if (losers.isEmpty()) {
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Pirates"), messageBean);
            send(messageBean);

            coreFunction();
        } else {

            //Start from -1 so is ok
            shotIndex++;

            //If this was the last shot
            if (shotIndex >= shotList.size()) {
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Pirates"), messageBean);
                send(messageBean);

                coreFunction();
            } else {
                diceJustRolled = false;
                diceNeedToBeRolled = true;
                firstLoserAction();
            }
        }
    }

    private void firstLoserAction() {

        if (diceNeedToBeRolled) {
            CannonFire currentCannonFire = shotList.get(shotIndex);
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.CURRENT_SHOT, currentCannonFire.toString(), shotIndex + 1), messageBean);
            send(messageBean);

            //The dice is rolled by the first loser (the first player that loses against the enemy)
            diceJustRolled = true;
            diceNeedToBeRolled = false;
            rollDice(losers.getFirst());
        } else {
            diceJustRolled = false;
            //Applies the shot penalty to every loser
            for (Player player : losers) {
                applyShotPenalty(player);
            }
            if (activatingPlayers == 0) handleFiringPhase();
        }

    }

    /**
     * Applies the penalty for a shot received by the specified player. This involves determining if the shot hits the player's ship
     * and transitioning the player's state as necessary based on the size of the shot and
     * its impact.
     *
     * @param player the player targeted by the shot. This player's ship will be evaluated to determine if it was hit, and the corresponding
     *               penalties will be processed.
     */
    private void applyShotPenalty(Player player) {

        //Gets the result of the dice to retrieve coordinates of the shot
        int result = game.getFlightBoard().getDiceValue();

        int coordinate = 0;

        //Gets the shots
        CannonFire currentCannonFire = shotList.get(shotIndex);

        //Gets the direction of the shot
        Direction direction = currentCannonFire.getDirection();

        //Need to convert the result of the dice(a coordinate x or y, depending on shot's direction)
        if (direction.equals(Direction.TOP) || direction.equals(Direction.BOTTOM)) coordinate = xConverter(result);
        else if (direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT)) coordinate = yConverter(result);
        logger.info(coordinate);
        logger.info(direction);
        //Retrieves if the ship is hit
        Coordinates coordinates = player.getShip().isHitShot(direction, coordinate);
        logger.info(coordinates);
        //HIT
        if (coordinates != null) {

            MessageBean messageBean3 = new MessageBean();
            registerEvent(LogUtils.get(EventType.BEEN_HIT, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean3, player.getNickname());
            send(messageBean3);


            //If the shot is big, the component is always destroyed
            if (currentCannonFire.getSize().equals(Size.BIG)) {
                try {

                    //Updates the player
                    MessageBean messageBean = new MessageBean();
                    removeDestroyedComponents(direction, coordinate, coordinates, "big shot", player, messageBean);
                    send(messageBean);

                    if (player.getShip().checkFragmentation()) {

                        MessageBean messageBean2 = new MessageBean();
                        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "fix his ship"), messageBean2, player.getNickname());
                        send(messageBean2);

                        activatingPlayers++;
                        gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.FLYING_SHIP_FIX);
                    }
                } catch (EmptyCoordinatesException | InvalidIndexException | SolderedComponentException e) {
                    //Catch clause should be impossible due to checks that has been done before
                    logger.error("Invalid behaviour");
                    throw new RuntimeException(e);
                }
            }
            //If the shot is small
            else {
                //Saves in Player class info about the shots, so they can be retrieved by the corresponding player state
                player.setShotsDirection(direction);
                player.setShotsCoordinate(coordinate);

                MessageBean messageBean4 = new MessageBean();
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate his shield"), messageBean4, player.getNickname());
                send(messageBean4);

                activatingPlayers++;
                //Transitions to the state where he can activate shields
                gameController.getPlayerFiniteStateMachine(player).transition(PlayerStateName.ACTIVATING_SHIELDS);
            }
        } else {
            //The player is safe because the shot missed his ship
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.BEEN_MISSED, "shot"), messageBean, player.getNickname());
            send(messageBean);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * updates the local references of the players and then choose the action based on the PiratesCardPhase.
     * if {@link PiratesCardPhase#ATTACKING} compute the firepower of the player to verify if he has won or lost
     * If {@link PiratesCardPhase#FIRING}, all players waits until every player activated shields or fixed his ship.
     */
    @Override
    protected void handle() {

        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        if (losers != null)
            losers = losers.stream().filter(Objects::nonNull).map(l -> game.getPlayerByNickname(l.getNickname())).collect(Collectors.toCollection(ArrayList::new));


        switch (piratesCardPhase) {
            //If the phase of the card is attacking, compute the firepower of the player to verify if he has won or lost
            case ATTACKING -> {
                if (someoneAcceptingReward) {
                    someoneAcceptingReward = false;
                    rewardAcceptance();
                } else computeFirePower();
            }

            //If the phase of the card is firing, all players waits until every player activated shields or fixed his ship.
            case FIRING -> {
                if (diceJustRolled) {
                    firstLoserAction();
                } else {
                    registeredPlayers++;
                    //If every player activated shield or fixed the ship, continue with the next shot
                    if (registeredPlayers == activatingPlayers) {
                        handleFiringPhase();
                    }
                }


            }
        }
    }

    /**
     * gets Attribute and initializes attributes for this card, then call {@link #handleCannonActivationPhase()}.
     */
    @Override
    public void start() {

        //Means that every player will be compared with the pirate firepower
        piratesCardPhase = PiratesCardPhase.ATTACKING;
        shotIndex = -1;
        losers = new ArrayList<>();
        activatingPlayers = 0;
        registeredPlayers = 0;
        someoneAcceptingReward = false;
        diceNeedToBeRolled = false;
        diceJustRolled = false;

        shotList = game.getAttributeExtractorVisitor().getShotsList();
        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        gainedCredits = game.getAttributeExtractorVisitor().getGainedCredits();
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequiredCannonStrength();


        handleCannonActivationPhase();

    }


    /**
     * Defines phases of the card
     * ATTACKING: Pirates are searching to defeat an enemy
     * FIRING: Pirates have defeated a player and are firing him with shots
     */
    enum PiratesCardPhase {
        ATTACKING, FIRING
    }
}
