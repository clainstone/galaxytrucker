package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * Handle turns of the Slavers card.
 */
public class SlaversTurnHandler extends TurnHandler {
    Logger logger = LogManager.getLogger(SlaversTurnHandler.class);

    private Player playerInTurn;
    private int lostDays;
    private int requiredCannonStrength;
    private int lostCrewMembers;
    private SlaversPhase slaversPhase;
    private int gainedCredits;
    private boolean rewardNeedsToBeDecided;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor.
     *
     * @param gameController       the current {@link GameController} associated with the player in turn.
     * @param turnHandlerContainer {@link TurnHandlerContainer} used for the correct synchronization with switching between turns.
     */
    public SlaversTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    /**
     * Calculates the cannon strength of the player's ship during the Slavers card
     * and determines the outcome of the encounter against the enemy based on the
     * required cannon strength.
     */
    private void calculateCannonStrength() {

        double cannonStrength = playerInTurn.getShip().calculateFirePower();

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.DECLARED_FIRE_POWER, cannonStrength), messageBean, playerInTurn.getNickname());


        if (cannonStrength < requiredCannonStrength) {
            registerEvent(LogUtils.get(EventType.LOST_AGAINST_ENEMY, "Slavers"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            handleLose();
        } else if (cannonStrength == requiredCannonStrength) {
            registerEvent(LogUtils.get(EventType.DREW_AGAINST_ENEMY, "Slavers"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            handleDraw();
        } else {
            registerEvent(LogUtils.get(EventType.WON_AGAINST_ENEMY, "Slavers"), messageBean, playerInTurn.getNickname());
            send(messageBean);
            rewardNeedsToBeDecided = true;
            handleWin();
        }
    }

    /**
     * Handles the scenario where the player loses against the enemy
     */
    private void handleLose() {

        int crewMembers = playerInTurn.getShip().getNumOfCrewMembers();

        //If the player lost all crew members, he can't remove them from his ship
        if (crewMembers < lostCrewMembers) {

            //Removes all crew members from the ship
            playerInTurn.getShip().removeAllCrewMembers();
            playerInTurn.setCrewMembersToBeRemoved(0);

            MessageBean messageBean = new MessageBean();
            messageBean.setPlayer(playerInTurn);
            registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "crew members"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            attackNextPlayer();

        } else {
            //Can choose what crew members remove
            slaversPhase = SlaversPhase.LOSE;

            //This will be retrieved by the state that handles the removal of crew members
            logger.info(lostCrewMembers);
            playerInTurn.setCrewMembersToBeRemoved(lostCrewMembers);

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove crew members"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_CREW);
        }
    }

    /**
     * Handles the scenario where the player drew against the enemy
     */
    private void handleDraw() {
        //Nothing happens to the player, but the enemy continues to attack players in flight order
        attackNextPlayer();
    }

    /**
     * Handles the scenario where the player won against the enemy
     */
    private void handleWin() {
        //WIN
        //Wait for the player to accept the reward

        if (rewardNeedsToBeDecided) {
            decideRewardAcceptance(playerInTurn);
            return;
        } else {
            if (playerInTurn.getAcceptedReward()) {
                //The player accepted the reward, so he gains credits and lost days

                playerInTurn.addCredits(gainedCredits);
                game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

                MessageBean messageBean = new MessageBean();
                messageBean.setPlayer(playerInTurn);
                messageBean.setFlightBoard(game.getFlightBoard());

                registerEvent(LogUtils.get(EventType.RECEIVING_CREDITS, gainedCredits), messageBean, playerInTurn.getNickname());
                registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());


                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Slavers"), messageBean);

                send(messageBean);
                coreFunction();
            } else {
                //The player didn't accept the reward.
                MessageBean messageBean = new MessageBean();
                registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Slavers"), messageBean);
                send(messageBean);

                coreFunction();
            }
        }
    }

    /**
     * Executes the process of attacking the next player in the game during the Slavers turn card
     * This method determines the next player to attack and transitions his state to the activating cannons state
     */
    private void attackNextPlayer() {
        slaversPhase = SlaversPhase.ATTACKING;
        String nextPlayer;

        //Finds the next player to attack
        if (playerInTurn == null) {
            nextPlayer = getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(nextPlayer);
        } else {
            nextPlayer = getNextPlayer(playerInTurn.getNickname());
            if (nextPlayer != null) playerInTurn = game.getPlayerByNickname(nextPlayer);
        }

        //If the current player was the last in flight order, this means that the enemy wasn't defeated yet
        if (nextPlayer != null) {

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.BEING_ATTACKED), messageBean, playerInTurn.getNickname());
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons"), messageBean, playerInTurn.getNickname());
            send(messageBean);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        } else {

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Slavers"), messageBean);
            send(messageBean);

            coreFunction();
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * this method updates the local references of the player in turn,
     * then handles the next phase for the Slavers card and in case of the player victory.
     * {@link #handleWin()}
     * if the slavers card's phase is attacking it calculates the PlayerInTurn's Cannon Strength,
     * if it's lose it goes to the next player
     */
    @Override
    protected void handle() {
        //Updates local references
        if (playerInTurn != null) playerInTurn = updatePlayer(playerInTurn);
        if (rewardNeedsToBeDecided) {
            rewardNeedsToBeDecided = false;
            handleWin();
        } else {
            switch (slaversPhase) {
                case ATTACKING -> calculateCannonStrength();
                case LOSE -> attackNextPlayer();
            }
        }


    }

    /**
     * this method starts the logic of the Slavers card.
     * it sets the required attributes for comparing players' firepower
     */
    @Override
    public void start() {

        //The first phase of this card is always attacking.
        //Every player should compare his cannon strength with the required strength of the enemy
        slaversPhase = SlaversPhase.ATTACKING;
        rewardNeedsToBeDecided = false;
        //Store card's attributes
        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        lostCrewMembers = game.getAttributeExtractorVisitor().getLostCrewMembers();
        gainedCredits = game.getAttributeExtractorVisitor().getGainedCredits();
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequiredCannonStrength();

        attackNextPlayer();
    }

    /**
     * Enum that represents the phases of the Slavers card.
     */
    enum SlaversPhase {

        //The enemy is attacking players
        ATTACKING,

        //The enemy defeated a player, so he needs to remove crew members from his ship
        LOSE
    }
}
