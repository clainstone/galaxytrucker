package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.deck.SmallDeck;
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
        GameContextBean gameContextBean = game.getGameContextBean();
        try {
            getPlayerFiniteStateMachine().getCyclicBarrier().await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        gameContextBean.setTriggerTimer(true); //triggera il timer nelle gui/tui locali player: il timer remoto non invia continuamente aggiornamenti a quelli locali
        messageBean.setGameContextBean(gameContextBean);
        grantCommand("DRAW_COVERED", this::DrawCoveredCardCommand);
        messageBean.addCommand("DRAW_COVERED");
        grantCommand("DRAW_UNCOVERED", this::DrawUncoveredCardCommand);
        messageBean.addCommand("DRAW_UNCOVERED");
        //il timer quando si stoppa deve prendere il lock sul player sennò si rischia di fare due volte la stessa cosa
        grantCommand("STOP_BUILDING", this::StopBuildingCommand);
        messageBean.addCommand("STOP_BUILDING");
        grantCommand("PEEK_PILE", this::PeekPileOfCardsCommand);
        messageBean.addCommand("PEEK_PILE");
        grantCommand("START_TIMER", this::StartNewTimerCommand);
        messageBean.addCommand("START_TIMER");
        messageBean.setPrompt("You can start building your ship");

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
            ArrayList<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
            if (coveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no covered tiles");
                send(messageBean);
            } else {
                ShipComponent shipComponent = componentPool.uncoverCoveredComponent();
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
        int index;
        synchronized (componentPool) {
            ArrayList<ShipComponent> uncoveredTiles = componentPool.getUncoveredTiles();
            if (uncoveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no uncovered tiles");
                send(messageBean);
            } else {
                try {
                    HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
                    index = Integer.parseInt(attributesMap.get("attribute1"));
                    try {
                        ShipComponent shipComponent = componentPool.removeUncoveredComponent(index);
                        PlayerHand playerHand = player.getPlayerHand();
                        playerHand.setCurrentTile(shipComponent);
                        messageBean.setPrompt("You catch " + shipComponent.getName() + " tile");
                        messageBean.setPlayerHand(playerHand);
                        messageBean.setDrawnUncoveredTile(shipComponent);
                        send(messageBean);
                    } catch (IndexOutOfBoundsException e) {
                        messageBean.setPrompt(e.getMessage());
                        send(messageBean);
                        return;
                    }
                } catch (NumberFormatException e) {
                    messageBean.setPrompt("Invalid index");
                    send(messageBean);
                    return;
                }

            }
            playerFiniteStateMachine.transition(new BuildingBusyHandState(getGame(), getPlayerFiniteStateMachine()));
        }
    }

    private void StopBuildingCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        messageBean.setPrompt("You have stopped building your ship");
        send(messageBean);
        getPlayerFiniteStateMachine().transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }

    private void PeekPileOfCardsCommand(InputMessage inputMessage) {
        HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        FlightBoard flightBoard = getGame().getFlightBoard();
        int whichDeck;
        try {
            whichDeck = Integer.parseInt(attributesMap.get("attribute1"));
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid attribute type");
            send(messageBean);
            return;
        }
        //ogni volta che prende un qualcosa di nuovo la mano del giocatore va inizializzata
        //la visione delle carte nel mazzetto appena preso viene gestita in locale
        GameContextBean gameContextBean = getGame().getGameContextBean();
        String playerNick = getPlayerFiniteStateMachine().getPlayerName();
        synchronized (gameContextBean) {
            if (whichDeck == 1) {
                if (gameContextBean.getFirstDeckHolder().equals("null")) {
                    gameContextBean.setFirstDeckHolder(playerNick);
                    SmallDeck smallDeck = flightBoard.getFirstDeck();
                    PlayerHand playerHand = getPlayerFiniteStateMachine().getPlayer().getPlayerHand();
                    playerHand.setWatchedSmallDeck(smallDeck);
                    messageBean.setPlayerHand(playerHand);
                    messageBean.setPrompt("You are now watching the first deck");
                    send(messageBean);
                } else {
                    messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                    send(messageBean);
                    return;
                }
            } else if (whichDeck == 2) {
                if (gameContextBean.getSecondDeckHolder().equals("null")) {
                    gameContextBean.setSecondDeckHolder(playerNick);
                    SmallDeck smallDeck = flightBoard.getSecondDeck();
                    PlayerHand playerHand = getPlayerFiniteStateMachine().getPlayer().getPlayerHand();
                    playerHand.setWatchedSmallDeck(smallDeck);
                    messageBean.setPlayerHand(playerHand);
                    messageBean.setPrompt("You are now watching the second deck");
                    send(messageBean);
                } else {
                    messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                    send(messageBean);
                    return;
                }
            } else if (whichDeck == 3) {
                if (gameContextBean.getThirdDeckHolder().equals("null")) {
                    gameContextBean.setThirdDeckHolder(playerNick);
                    SmallDeck smallDeck = flightBoard.getThirdDeck();
                    PlayerHand playerHand = getPlayerFiniteStateMachine().getPlayer().getPlayerHand();
                    playerHand.setWatchedSmallDeck(smallDeck);
                    messageBean.setPlayerHand(playerHand);
                    messageBean.setPrompt("You are now watching the third deck");
                    send(messageBean);
                } else {
                    messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                    send(messageBean);
                    return;
                }
            } else if (whichDeck == 4) {
                messageBean.setPrompt("You can't watch the fourth deck, is not permitted");
                send(messageBean);
                return;
            } else {
                messageBean.setPrompt("Invalid parameter value, there are only 4 decks on the board");
                send(messageBean);
                return;
            }
        }
        getPlayerFiniteStateMachine().transition(new BuildingHoldingDeckState(getGame(), getPlayerFiniteStateMachine()));
    }

    private void StartNewTimerCommand(InputMessage inputMessage) {
        Game game = getGame();
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                throw new IllegalStateException("Illegal state");
            }
            MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
            try {
                game.getFlightBoard().getTimer().start();
                int oldValue = gameContextBean.getCurrentTimerPosition();
                gameContextBean.setCurrentTimerPosition(oldValue + 1);
                messageBean.setGameContextBean(gameContextBean);
                messageBean.setPrompt("You started the timer");
            } catch (StillRunningTimerException e) {
                messageBean.setPrompt(e.getMessage());
            }
        }
    }

    public void TimerCallBack() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        PlayerFiniteStateMachine playerFiniteStateMachine = getPlayerFiniteStateMachine();
        synchronized (gameContextBean) {
            if(gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("Timer elapsed, your building phase has ended");
                send(messageBean);
                playerFiniteStateMachine.transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
            }
            else{
                messageBean.setPrompt("Timer elapsed, but you can continue building your ship");
                send(messageBean);
            }
        }
    }
}
