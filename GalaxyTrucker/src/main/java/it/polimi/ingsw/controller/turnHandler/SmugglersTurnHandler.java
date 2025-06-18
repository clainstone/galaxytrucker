package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;
import java.util.stream.Collectors;


/**
 * Handle turns of the Smugglers card.
 */
public class SmugglersTurnHandler extends TurnHandler{
    private int requiredCannonStrength;
    private Player playerInTurn;
    private int lostDays;
    private SmugglersPhase phase;
    private int lostGoods;
    private boolean rewardNeedsToBeDecided;

    public SmugglersTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        //Updates local references
        if(playerInTurn!=null) playerInTurn = updatePlayer(playerInTurn);

        if(rewardNeedsToBeDecided){
            rewardNeedsToBeDecided = false;
            handleWin();
        }
        else{
            switch (phase) {
                case ATTACKING -> handleAttackingPhase();
                case  LOSE -> nextPlayer();
                case WIN -> end();
            }
        }


    }

    @Override
    public void start() {

        //Retrieves and stores attributes of the card
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequiredCannonStrength();
        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        lostGoods = game.getAttributeExtractorVisitor().getLostGoods();
        String firstPlayer = getFirstPlayer();

        //Sets the state of the phase of the card
        phase = SmugglersPhase.ATTACKING;

        playerInTurn = game.getPlayerByNickname(firstPlayer);

        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.BEING_ATTACKED ), messageBean, playerInTurn.getNickname() );
        registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons" ), messageBean, playerInTurn.getNickname() );
        send(messageBean);

        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
    }

    /**
     * Handles the attacking phase of the smuggler's card. This method
     * evaluates the player's firepower and determines the outcome of the phase (win, lose, or draw).
     */
    private void handleAttackingPhase(){

        //Calculates the firepower of the player
        double firePower = playerInTurn.getShip().calculateFirePower();

        MessageBean messageBean1 = new MessageBean();
        registerEvent(LogUtils.get(EventType.DECLARED_FIRE_POWER, firePower), messageBean1, playerInTurn.getNickname());
        send(messageBean1);

        //LOSE
        if(firePower < requiredCannonStrength){

            MessageBean messageBean3 = new MessageBean();
            registerEvent(LogUtils.get(EventType.LOST_AGAINST_ENEMY, "smmugglers"), messageBean3, playerInTurn.getNickname() );
            send(messageBean3);


            //Change the phase of this card, now the player that loses needs to remove goods from the ship
            phase = SmugglersPhase.LOSE;

            //List of goods sorted by value, the most valuable ones are at the beginning of the list
            ArrayList<Goods> goodsSorted = playerInTurn.getShip().getGoodsSorted();

            //List of goods sorted by value, the most valuable ones are at the beginning of the list,
            // truncated to the number of goods to be lost
            ArrayList<Goods> mostValuableTruncated = goodsSorted
                    .stream().limit(lostGoods).collect(Collectors.toCollection(ArrayList::new));

            //If the player has enough goods to remove, he can remove them manually
            if(goodsSorted.size() >= lostGoods){

                //He can choose what goods to remove
                playerInTurn.setMostValuableGoods(mostValuableTruncated);

                MessageBean messageBean2 = new MessageBean();
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove goods" ), messageBean2, playerInTurn.getNickname() );
                send(messageBean2);

                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_GOODS);
                return;
            }
            else{

                //Removes all goods from the ship
                playerInTurn.getShip().removeAllGoods();

                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "goods", "so he's going to remove all goods and batteries"), messageBean, playerInTurn.getNickname());

                int delta = lostGoods - goodsSorted.size();
                int numOfBatteries = playerInTurn.getShip().getNumOfBatteries();

                if(numOfBatteries<delta){
                    //Removes all batteries
                    playerInTurn.getShip().removeAllBatteries();
                    messageBean.setPlayer(playerInTurn);
                    registerEvent(LogUtils.get(EventType.NOT_ENOUGH_ITEM, "batteries", "so he's going to remove all batteries"), messageBean, playerInTurn.getNickname());
                    send(messageBean);
                    nextPlayer();
                }
                else{
                    //He can choose what batteries to remove

                    playerInTurn.setBatteryToBeRemoved(delta);
                    messageBean.setPlayer(playerInTurn);
                    registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "remove batteries"), messageBean, playerInTurn.getNickname());
                    send(messageBean);
                    gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_BATTERIES);
                    return;
                }
            }
        }
        //DRAW
        else if(firePower == requiredCannonStrength){
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.DREW_AGAINST_ENEMY), messageBean, playerInTurn.getNickname());
            send(messageBean);

            //The enemy attacks the next player
            nextPlayer();
        }
        //WIN
        else{
            phase = SmugglersPhase.WIN;

            MessageBean messageBean4 = new MessageBean();
            registerEvent(LogUtils.get(EventType.WON_AGAINST_ENEMY, "smugglers"), messageBean4, playerInTurn.getNickname() );
            send(messageBean4);

            rewardNeedsToBeDecided = true;
            handleWin();
        }
    }

    private void handleWin(){
        if(rewardNeedsToBeDecided){
            decideRewardAcceptance(playerInTurn);
            return;
        }
        else{
            if(playerInTurn.getAcceptedReward()) {

                game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);
                playerInTurn.setGoodsToLoad(game.getAttributeExtractorVisitor().getGoodsList());

                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setFlightBoard(game.getFlightBoard());

                registerEvent(LogUtils.get(EventType.LOSING_FLIGHT_DAYS, lostDays), messageBean, playerInTurn.getNickname());
                registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "load goods"), messageBean, playerInTurn.getNickname());
                send(messageBean);

                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.MOVING_GOODS);
            }
            else{
                end();
            }
        }
    }

    private void nextPlayer(){
        phase = SmugglersPhase.ATTACKING;

        String nextPlayer = getNextPlayer(playerInTurn.getNickname());
        if(nextPlayer == null){
            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Smugglers"), messageBean);
            send(messageBean);

            coreFunction();
        }
        else{
            playerInTurn = game.getPlayerByNickname(nextPlayer);

            MessageBean messageBean = new MessageBean();
            registerEvent(LogUtils.get(EventType.BEING_ATTACKED ), messageBean, playerInTurn.getNickname() );
            registerEvent(LogUtils.get(EventType.RECEIVING_TURN_TO, "activate cannons" ), messageBean, playerInTurn.getNickname() );
            send(messageBean);


            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        }
    }

    private void end(){
        MessageBean messageBean = new MessageBean();
        registerEvent(LogUtils.get(EventType.END_PROCESSING_OF_A_CARD, "Smugglers"), messageBean);
        send(messageBean);

        coreFunction();
    }

    /**
     * Represents the different phases a smuggler card can be during his activation
     */
    enum SmugglersPhase{
        ATTACKING,
        WIN,
        LOSE
    }
}
