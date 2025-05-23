package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;

import java.util.ArrayList;
import java.util.stream.Collectors;


/**
 * The SmugglersTurnHandler class manages the turn logic specific to smuggler card
 * in the game.
 */
public class SmugglersTurnHandler extends TurnHandler{
    private int requiredCannonStrength;
    private Player playerInTurn;
    private int lostDays;
    private SmugglersPhase phase;
    private int lostGoods;

    public SmugglersTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        switch (phase) {
            case ATTACKING -> handleAttackingPhase();
            case  LOSE -> nextPlayer();
            case WIN -> end();
        }
    }

    @Override
    public void start() {
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequiredCannonStrength();
        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        lostGoods = game.getAttributeExtractorVisitor().getLostGoods();
        String firstPlayer = game.getFlightBoard().getFirstPlayer();

        phase = SmugglersPhase.ATTACKING;

        playerInTurn = game.getPlayerByNickname(firstPlayer);
        gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
    }

    private void handleAttackingPhase(){
        double firePower = playerInTurn.getShip().calculateFirePower();
        //LOSE
        if(firePower < requiredCannonStrength){
            phase = SmugglersPhase.LOSE;
            ArrayList<Goods> mostValuable = playerInTurn.getShip().getMostValuableGoods();
            ArrayList<Goods> mostValuableTruncated = mostValuable
                    .stream().limit(lostGoods).collect(Collectors.toCollection(ArrayList::new));

            if(mostValuable.size() == lostGoods){

                //Removes all goods from the ship
                playerInTurn.getShip().removeAllGoods();

                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setPrompt("You have lost " + mostValuable.size() + " goods");
                send(messageBean);
                nextPlayer();
            }
            else if(mostValuable.size() > lostGoods){

                //He can choose what goods to remove
                playerInTurn.setMostValuableGoods(mostValuableTruncated);
                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_GOODS);
                return;
            }
            else{
                //Not enough goods,remove all of them if presents, remove batteries if presents

                //Removes all goods from the ship
                playerInTurn.getShip().removeAllGoods();

                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                int delta = lostGoods - mostValuable.size();
                int numOfBatteries = playerInTurn.getShip().getNumOfBatteries();

                if(numOfBatteries<=delta){
                    //Removes all batteries
                    playerInTurn.getShip().removeAllBatteries();
                    messageBean.setPlayer(playerInTurn);
                    messageBean.setPrompt("You have lost " + mostValuable.size() + " goods, and " + numOfBatteries + " batteries");
                    send(messageBean);
                    nextPlayer();
                }
                else{
                    //He can choose what batteries to remove

                    playerInTurn.setBatteryToBeRemoved(delta);
                    messageBean.setPlayer(playerInTurn);
                    send(messageBean);
                    gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_BATTERIES);
                    return;
                }
            }
        }
        //DRAW
        else if(firePower == requiredCannonStrength){
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPrompt("You drew, but the enemy is not dead");
            send(messageBean);
            nextPlayer();
        }
        //WIN
        else{
            phase = SmugglersPhase.WIN;
            decideRewardAcceptance(playerInTurn);

            if(playerInTurn.getAcceptedReward()) {

                game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);
                playerInTurn.setTemporaryGoods(game.getAttributeExtractorVisitor().getGoodsList());

                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setPrompt("You have lost " + lostDays + " days");
                send(messageBean);

                gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.MOVING_GOODS);
            }
            else{
                MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
                messageBean.setPlayer(playerInTurn);
                messageBean.setPrompt("You decided to not accept the reward");
                send(messageBean);

                end();
            }
        }
    }

    private void nextPlayer(){
        phase = SmugglersPhase.ATTACKING;

        String nextPlayer = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
        if(nextPlayer == null){
            coreFunction();
        }
        else{
            playerInTurn = game.getPlayerByNickname(nextPlayer);
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        }
    }

    private void end(){
        MessageBean messageBean = new MessageBean();
        messageBean.setPrompt("The enemy has been defeated");
        sendToAll(messageBean);

        coreFunction();
    }

    enum SmugglersPhase{
        ATTACKING,
        WIN,
        LOSE
    }
}
