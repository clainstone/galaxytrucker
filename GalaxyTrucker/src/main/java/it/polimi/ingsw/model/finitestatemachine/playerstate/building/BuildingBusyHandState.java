package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.BusyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.deck.SmallDeck;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.PlayerHand;
import it.polimi.ingsw.visitor.TimerVisitor;

import java.util.HashMap;
import java.util.Optional;

public class BuildingBusyHandState extends PlayerState {
    public BuildingBusyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("BUILDING_BUSY_HAND_STATE");
        GameContextBean gameContextBean = game.getGameContextBean();
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        grantCommand("PLACE_COMPONENT_AT", this::PlaceComponentAtCommand);
        messageBean.addCommand("PLACE_COMPONENT_AT");
        grantCommand("BOOK_COMPONENT", this::BookComponentCommand);
        messageBean.addCommand("BOOK_COMPONENT");
        grantCommand("LEAVE_COMPONENT", this::LeaveComponentCommand);
        messageBean.addCommand("LEAVE_COMPONENT");
        grantCommand("START_TIMER", this::StartNewTimerCommand);
        messageBean.addCommand("START_TIMER");
        grantCommand("LEAVE_DECK_COMMAND", this::LeaveDeckCommand);
        messageBean.addCommand("LEAVE_DECK_COMMAND");
        messageBean.setPrompt("Now your hand is busy");
        send(messageBean);
    }


    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        timerVisitor.visit(this);
    }

    private void PlaceComponentAtCommand(InputMessage inputMessage) {
        int x;
        int y;
        int height = game.getShipHeight();
        int width = game.getShipWidth();
        HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
        PlayerHand playerHand = getPlayerHand();
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        GameContextBean gameContextBean = game.getGameContextBean();
        try {
            x = Integer.parseInt(attributesMap.get("x"));
            y = Integer.parseInt(attributesMap.get("y"));
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input parameter format");
            send(messageBean);
            return;
        }
        Ship ship = game.getShipByPlayer(playerFiniteStateMachine.getPlayer());
        Optional<ShipComponent> heldTile = playerHand.getCurrentTile();
        if (heldTile.isPresent()) {
            try { //success
                Coordinates coordinates = new Coordinates(x, y);
                ship.setComponentAt(coordinates, heldTile.get());
                messageBean.setPrompt("Placed component at " + x + "," + y);
                messageBean.setNewlyPlacedComponent(heldTile.get());
                heldTile.get().setCoordinates(coordinates);
                synchronized (gameContextBean) {
                    gameContextBean.addLastPlacedComponent(getPlayer().getNickname(), heldTile.get());
                }
                playerHand.setCurrentTile(null);
                messageBean.setPlayerHand(playerHand); //ricordati di impostarlo anche negli altri stati
                send(messageBean);
                playerFiniteStateMachine.transition(new BuildingEmptyHandState(game, playerFiniteStateMachine));
            } catch (BusyCoordinatesException e) {
                messageBean.setPrompt("Busy coordinates, try again with other values");
                send(messageBean);
                return;
            } catch (InvalidIndexException e) {
                throw new RuntimeException(e);
            }
        } else {
            throw new IllegalStateException("Illegal state, a player should held a tile now");
        }


    }

    private void BookComponentCommand(InputMessage inputMessage) {
        ShipDiscart shipDiscart = getShipDiscart();
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        PlayerHand playerHand = getPlayerHand();
        GameContextBean gameContextBean = game.getGameContextBean();
        if (shipDiscart.isFull()) {
            messageBean.setPrompt("Your ship discard is full, you can't book any component");
            send(messageBean);
            return;
        } else {
            Optional<ShipComponent> heldTile = playerHand.getCurrentTile();
            if (heldTile.isPresent()) {
                shipDiscart.AddComponent(heldTile.get());
                heldTile.get().setCanBePutBack(false);
                messageBean.setShipDiscart(shipDiscart);
                playerHand.setCurrentTile(null);
                messageBean.setPlayerHand(playerHand);
                messageBean.setPrompt("You have booked a component");
                send(messageBean);
                playerFiniteStateMachine.transition(new BuildingEmptyHandState(game, playerFiniteStateMachine));
            } else {
                throw new IllegalStateException("Illegal state, a player should held a tile now");
            }
        }
    }

    private void LeaveComponentCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        PlayerHand playerHand = getPlayerHand();
        ComponentPool componentPool = game.getComponentPool();
        GameContextBean gameContextBean = game.getGameContextBean();
        Optional<ShipComponent> heldTile = playerHand.getCurrentTile();
        if (heldTile.isPresent() && heldTile.get().getCanBePutBack()) {
            ShipComponent leftComponent = heldTile.get();
            playerHand.setCurrentTile(null);
            messageBean.setPlayerHand(playerHand);
            synchronized (componentPool) {
                componentPool.addUncoveredTile(leftComponent);
            }
            messageBean.setLeftComponent(leftComponent);
            messageBean.setPrompt("You left a component");
            send(messageBean);
            playerFiniteStateMachine.transition(new BuildingEmptyHandState(game, playerFiniteStateMachine));
        } else if(heldTile.isEmpty()) {
            messageBean.setPrompt("You have no tile in your hand");
            send(messageBean);
        }
        else{
            messageBean.setPrompt("A booked component can't be placed back");
            send(messageBean);
        }
    }

    //volendo si puó mettere protected
    private void StartNewTimerCommand(InputMessage inputMessage) {
        Game game = getGame();
        GameContextBean gameContextBean = getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean(getPlayer());
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("The timer is on the last slot, you can't start it again");
            }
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

    private void LeaveDeckCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        PlayerHand playerHand = getPlayerHand();
        ComponentPool componentPool = game.getComponentPool();
        GameContextBean gameContextBean = game.getGameContextBean();
        Optional<SmallDeck> heldDeck = playerHand.getWatchedSmallDeck();
        int count = 0;
        if (heldDeck.isPresent()) {
            synchronized (gameContextBean) {
                if (gameContextBean.getFirstDeckHolder().equals(getPlayer().getNickname())) {
                    playerHand.setWatchedSmallDeck(null);
                    messageBean.setPlayerHand(playerHand);
                    gameContextBean.setFirstDeckHolder("null");
                    messageBean.setPrompt("You left the first deck");
                    send(messageBean);
                    playerFiniteStateMachine.setCurrentState(new BuildingEmptyHandState(game, playerFiniteStateMachine));
                } else if (gameContextBean.getSecondDeckHolder().equals(getPlayer().getNickname())) {
                    playerHand.setWatchedSmallDeck(null);
                    messageBean.setPlayerHand(playerHand);
                    gameContextBean.setSecondDeckHolder("null");
                    messageBean.setPrompt("You left the second deck");
                    send(messageBean);
                    playerFiniteStateMachine.setCurrentState(new BuildingEmptyHandState(game, playerFiniteStateMachine));
                } else if (gameContextBean.getThirdDeckHolder().equals(getPlayer().getNickname())) {
                    playerHand.setWatchedSmallDeck(null);
                    messageBean.setPlayerHand(playerHand);
                    gameContextBean.setThirdDeckHolder("null");
                    messageBean.setPrompt("You left the third deck");
                    send(messageBean);
                    playerFiniteStateMachine.setCurrentState(new BuildingEmptyHandState(game, playerFiniteStateMachine));
                } else {
                    throw new IllegalStateException("Illegal state, a player should held a deck now");
                }
            }
        } else {
            messageBean.setPrompt("You have no deck");
            send(messageBean);
        }
    }

    public void TimerCallBack() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean(getPlayer());
        PlayerFiniteStateMachine playerFiniteStateMachine = getPlayerFiniteStateMachine();
        PlayerHand playerHand = getPlayerHand();
        Optional<ShipComponent> heldTile = playerHand.getCurrentTile();
        ShipDiscart shipDiscart = getShipDiscart();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("Timer elapsed, your building phase has ended");

            } else {
                messageBean.setPrompt("Timer elapsed, but you can continue building your ship");
                send(messageBean);
            }
        }
        if (heldTile.isPresent()) {
            shipDiscart.AddComponent(heldTile.get());
            messageBean.setShipDiscart(shipDiscart);
            playerHand.setCurrentTile(null);
            messageBean.setPlayerHand(playerHand);
        } else {
            throw new IllegalStateException("Illegal state, a player should held a tile now");
        }
        send(messageBean);
        playerFiniteStateMachine.transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }


}

