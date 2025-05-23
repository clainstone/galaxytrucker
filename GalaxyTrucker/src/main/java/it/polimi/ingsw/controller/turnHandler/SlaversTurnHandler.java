package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.model.Player.Player;

public class SlaversTurnHandler extends TurnHandler {
    private Player playerInTurn;
    private int lostDays;
    private int requiredCannonStrength;
    private int lostCrewMembers;
    private SlaversPhase slaversPhase;
    private int gainedCredits;

    public SlaversTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
    }

    @Override
    protected void handle() {
        switch (slaversPhase) {
            case ATTACKING -> calculateCannonStrength();
            case LOSE -> attackNextPlayer();
        }
    }

    @Override
    public void start() {
        slaversPhase = SlaversPhase.ATTACKING;

        lostDays = game.getAttributeExtractorVisitor().getLostDays();
        lostCrewMembers = game.getAttributeExtractorVisitor().getLostCrewMembers();
        gainedCredits = game.getAttributeExtractorVisitor().getGainedCredits();
        requiredCannonStrength = game.getAttributeExtractorVisitor().getRequiredCannonStrength();

        attackNextPlayer();
    }

    private void calculateCannonStrength() {

        double cannonStrength = playerInTurn.getShip().calculateFirePower();
        if(cannonStrength < requiredCannonStrength) {
            handleLose();
        }
        else if(cannonStrength == requiredCannonStrength) {
            handleDraw();
        }
        else{
            handleWin();
        }
    }

    private void handleLose(){
        //LOSE
        int crewMembers = playerInTurn.getShip().getNumOfCrewMembers();
        if(crewMembers <= lostCrewMembers) {
            //Has lost the game because he lose all crew members

            playerInTurn.getShip().removeAllCrewMembers();

            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setPrompt("You lose all your crew members");

            send(messageBean);

            attackNextPlayer();

        }
        else{
            //Can choose what crew members remove

            slaversPhase = SlaversPhase.LOSE;
            playerInTurn.setCrewMembersToBeRemoved(lostCrewMembers);

            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.REMOVING_CREW);
        }
    }

    private void handleDraw(){
        //DRAW

        MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
        messageBean.setPrompt("You drew with this enemy, nothing happen to you");
        send(messageBean);

        attackNextPlayer();
    }

    private void handleWin(){
        //WIN
        decideRewardAcceptance(playerInTurn);
        if(playerInTurn.getAcceptedReward()){
            playerInTurn.addCredits(gainedCredits);
            game.getFlightBoard().addPlayerPos(playerInTurn.getNickname(), -lostDays);

            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPlayer(playerInTurn);
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setPrompt("You gained " + gainedCredits + " credits, but you lost " + lostDays + " days" );
            send(messageBean);

            MessageBean messageBean2 = new MessageBean();
            messageBean2.setPrompt("The enemy has been defeated");
            sendToAll(messageBean2);

            coreFunction();
        }
        else{
            MessageBean messageBean = new MessageBean(playerInTurn.getNickname());
            messageBean.setPrompt("You decided to not accept the reward");
            send(messageBean);

            MessageBean messageBean2 = new MessageBean();
            messageBean2.setPrompt("The enemy has been defeated");
            sendToAll(messageBean2);

            coreFunction();
        }
    }

    private void attackNextPlayer() {
        slaversPhase = SlaversPhase.ATTACKING;
        String nextPlayer;
        if (playerInTurn == null) {
            nextPlayer = game.getFlightBoard().getFirstPlayer();
            playerInTurn = game.getPlayerByNickname(nextPlayer);
        } else {
            nextPlayer = game.getFlightBoard().getNextPlayer(playerInTurn.getNickname());
          if(nextPlayer != null)  playerInTurn = game.getPlayerByNickname(nextPlayer);
        }
        if (nextPlayer != null) {
            gameController.getPlayerFiniteStateMachine(playerInTurn).transition(PlayerStateName.ACTIVATING_CANNONS);
        } else {
            MessageBean messageBean = new MessageBean();
            messageBean.setPrompt("All players have been attacked");
            sendToAll(messageBean);

            coreFunction();
        }
    }

    enum SlaversPhase {
        ATTACKING,
        LOSE
    }
}
