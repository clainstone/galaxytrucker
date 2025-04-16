package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.board.FlightBoard;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.model.player.PlayerHand;
import it.polimi.ingsw.visitor.TimerVisitor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.BrokenBarrierException;

public class BuildingEmptyHandState extends PlayerState {


    public BuildingEmptyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_EMPTY_HAND_STATE");
        GameContextBean gameContextBean = getGame().getGameContextBean();
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        game.getFlightBoard().getTimer().start();
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        gameContextBean.setTriggerTimer(true);
        messageBean.setGameContextBean(gameContextBean);
        grantCommand("dc", this::DrawCoveredCardCommand);
        messageBean.addCommand("dc");
        grantCommand("du", this::DrawUncoveredCardCommand);
        messageBean.addCommand("du");
        grantCommand("stop", this::StopBuildingCommand);
        messageBean.addCommand("stop");
        grantCommand("p", this::PeekPileOfCardsCommand);
        messageBean.addCommand("lp");
        messageBean.setPrompt("You can start building your ship");
        if (isSuperUser()) {
            gameContextBean.setCurrentTimerPosition(1);
            gameContextBean.setFirstDeckHolder("null");
            gameContextBean.setSecondDeckHolder("null");
            gameContextBean.setThirdDeckHolder("null");
        }

    }

    @Override
    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        timerVisitor.visit(this);
    }

    private void DrawCoveredCardCommand(InputMessage inputMessage) {
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayerFiniteStateMachine().getPlayer();
        MessageBean messageBean = new MessageBean(player);
        synchronized (componentPool) {
            ArrayList<ShipComponent> coveredTiles = componentPool.getUncoveredTiles();
            if (coveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no uncovered tiles");
                send(messageBean);
            } else {
                Random random = new Random();
                int index = random.nextInt(coveredTiles.size());
                ShipComponent shipComponent = coveredTiles.remove(index);
                PlayerHand playerHand = player.getPlayerHand();
                playerHand.setCurrentTile(shipComponent);
                messageBean.setPrompt("You have uncovered " + shipComponent.getName() + " tile");
                messageBean.setPlayerHand(playerHand);
                messageBean.setDrawnCoveredTile(shipComponent);
                send(messageBean);
            }
            playerFiniteStateMachine.transition(new BuildingBusyHandState(getGame(), getPlayerFiniteStateMachine()));
        }
    }

    private void DrawUncoveredCardCommand(InputMessage inputMessage) {
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayerFiniteStateMachine().getPlayer();
        MessageBean messageBean = new MessageBean(player);
        synchronized (componentPool) {
            ArrayList<ShipComponent> coveredTiles = componentPool.getUncoveredTiles();
            if (coveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no uncovered tiles");
                send(messageBean);
            } else {
                Random random = new Random();
                int index = random.nextInt(coveredTiles.size());
                ShipComponent shipComponent = coveredTiles.remove(index);
                PlayerHand playerHand = player.getPlayerHand();
                playerHand.setCurrentTile(shipComponent);
                messageBean.setPrompt("You have uncovered " + shipComponent.getName() + " tile");
                messageBean.setPlayerHand(playerHand);
                messageBean.setDrawnCoveredTile(shipComponent);
                send(messageBean);
            }
            playerFiniteStateMachine.transition(new BuildingBusyHandState(getGame(), getPlayerFiniteStateMachine()));
        }
    }

    private void StopBuildingCommand(InputMessage inputMessage) {

    }

    private void PeekPileOfCardsCommand(InputMessage inputMessage) {

    }

    //é una callback non un comando
    private void TimerElapsed() {
    }

    //se scade il timer nell'ultima posizione viene chiamato in timerElapsed
    private void StopAssemblingCommand() {

    }

    private void ForcedStopAssembling() {

    }

    private void BookComponentCommand(InputMessage inputMessage) {
    }

    private void leaveComponentCommand(InputMessage inputMessage) {

    }

    private void PlaceComponentCommand(InputMessage inputMessage) {
    }

    private void WeldComponentCommand(InputMessage inputMessage) {
    }

    private void RotateCardCommand(InputMessage inputMessage) {
    }

    private void GetRemainingTime(InputMessage inputMessage) {
    }

    private void StartNewTimer(InputMessage inputMessage) {
    }


    public void TimerCallBack() {
    }


    public void transition() {

    }

}
