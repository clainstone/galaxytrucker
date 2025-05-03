package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.RotateDirection;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.controller.visitor.TimerVisitor;

import java.util.ArrayList;
import java.util.HashMap;

public class EmptyHandState extends PlayerState {

    public EmptyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("BUILDING_EMPTY_HAND_STATE",messageBean);
        GameContextBean gameContextBean = game.getGameContextBean();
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
        grantCommand("PLACE_BOOKED_COMPONENT", this::PlaceBookedComponentCommand);
        messageBean.addCommand("PLACE_BOOKED_COMPONENT");
        grantCommand("REMOVE_COMPONENT", this::RemoveComponentCommand);
        messageBean.addCommand("REMOVE_COMPONENT");
        grantCommand("ROTATE_COMPONENT", this::RotateComponentCommand);
        messageBean.addCommand("ROTATE_COMPONENT");
        messageBean.setPrompt("You can start building your ship");
        send(messageBean);
    }

    @Override
    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        timerVisitor.visit(this);
    }

    private void DrawCoveredCardCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayer();
        GameContextBean gameContextBean = game.getGameContextBean();
        synchronized (componentPool) {
            ArrayList<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
            if (coveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no covered tiles");
                send(messageBean);
                return;
            } else {
                ShipComponent shipComponent = componentPool.uncoverCoveredComponent();
                shipComponent.setCanBePutBack(true);
                ShipComponent lastPlacedComponent = player.getLastPlacedComponent();
                if (lastPlacedComponent != null) lastPlacedComponent.setIsSoldered(true);
                player.setLastPlacedComponent(shipComponent);
                PlayerHand playerHand = player.getPlayerHand();
                playerHand.setCurrentTile(shipComponent);
                messageBean.setPrompt("You have uncovered " + shipComponent.getName() + " tile");
                messageBean.setPlayer(player);
                messageBean.setDrawnCoveredTile(shipComponent);
                send(messageBean);
                playerFiniteStateMachine.transition(new BusyHandState(getGame(), getPlayerFiniteStateMachine())); //attento a non riprendere il lock
            }
        }
    }

    private void DrawUncoveredCardCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayer();
        GameContextBean gameContextBean = game.getGameContextBean();
        int index;
        synchronized (componentPool) {
            ArrayList<ShipComponent> uncoveredTiles = componentPool.getUncoveredTiles();
            if (uncoveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no uncovered tiles");
                send(messageBean);
                return;
            } else {
                try {
                    HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
                    index = Integer.parseInt(attributesMap.get("index"));
                    try {
                        ShipComponent shipComponent = componentPool.removeUncoveredComponent(index);
                        PlayerHand playerHand = player.getPlayerHand();
                        playerHand.setCurrentTile(shipComponent);
                        messageBean.setPrompt("You catch " + shipComponent.getName() + " tile");
                        messageBean.setPlayer(player);
                        messageBean.setDrawnUncoveredTile(shipComponent);
                        ShipComponent lastPlacedComponent = player.getLastPlacedComponent();
                        if (lastPlacedComponent != null) lastPlacedComponent.setIsSoldered(true);
                        player.setLastPlacedComponent(shipComponent);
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
            playerFiniteStateMachine.transition(new BusyHandState(getGame(), getPlayerFiniteStateMachine()));
        }
    }

    private void StopBuildingCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        messageBean.setPrompt("You have stopped building your ship");
        send(messageBean); //se hai una carta, mazzo in mano non puoi decidere di fermare la costruzione della nave, devi prima posarlo
        getPlayerFiniteStateMachine().transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }

    private void PeekPileOfCardsCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        Ship ship = game.getShipByPlayer(getPlayer());
        if (ship.getShipgrid().getNumOfComponents() > 0) {
            HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
            FlightBoard flightBoard = getGame().getFlightBoard();
            int whichDeck;
            try {
                whichDeck = Integer.parseInt(attributesMap.get("index"));
            } catch (NumberFormatException e) {
                messageBean.setPrompt("Invalid attribute type");
                send(messageBean);
                return;
            }
            GameContextBean gameContextBean = getGame().getGameContextBean();
            String playerNick = getPlayerFiniteStateMachine().getPlayerName();
            synchronized (gameContextBean) {
                if (whichDeck == 1) {
                    if (gameContextBean.getFirstDeckHolder().equals("null")) {
                        gameContextBean.setFirstDeckHolder(playerNick);
                        ShipComponent lastPlacedShipComponent = getPlayer().getLastPlacedComponent();
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getFirstDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
                        playerHand.setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setPrompt("You are now watching the first deck");
                        messageBean.setGameContextBean(gameContextBean);
                        send(messageBean);
                    } else {
                        messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                        send(messageBean);
                        return;
                    }
                } else if (whichDeck == 2) {
                    if (gameContextBean.getSecondDeckHolder().equals("null")) {
                        gameContextBean.setSecondDeckHolder(playerNick);
                        ShipComponent lastPlacedShipComponent = getPlayer().getLastPlacedComponent();
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getSecondDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
                        playerHand.setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setPrompt("You are now watching the first deck");
                        messageBean.setGameContextBean(gameContextBean);
                        send(messageBean);
                    } else {
                        messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                        send(messageBean);
                        return;
                    }
                } else if (whichDeck == 3) {
                    if (gameContextBean.getThirdDeckHolder().equals("null")) {
                        gameContextBean.setThirdDeckHolder(playerNick);
                        ShipComponent lastPlacedShipComponent = getPlayer().getLastPlacedComponent();
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getThirdDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
                        playerHand.setWatchedSmallDeck(smallDeck);
                        messageBean.setPlayer(getPlayer());
                        messageBean.setPrompt("You are now watching the first deck");
                        messageBean.setGameContextBean(gameContextBean);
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
            getPlayerFiniteStateMachine().transition(new BusyHandState(getGame(), getPlayerFiniteStateMachine()));
        } else {
            messageBean.setPrompt("You cant hold a deck, you didn't place any component on your ship");
            send(messageBean);
        }
    }


    private void PlaceBookedComponentCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int whichComponent;
        int x;
        int y;
        ShipDiscart shipDiscart = getShipDiscart();
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        if (shipDiscart.isEmpty()) {
            messageBean.setPrompt("You don't have any component on your shipDiscard");
            send(messageBean);
            return;
        } else {
            try {
                whichComponent = Integer.parseInt(inputCommand.getAttributesMap().get("index")); //
                x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
                y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
                Coordinates coordinates = new Coordinates(x, y);
                ShipComponent component = shipDiscart.removeComponent(whichComponent);
                messageBean.setPlayer(getPlayer());
                ship.setComponentAt(coordinates, component);
              //  messageBean.setNewlyPlacedComponent(component);
                getPlayer().getLastPlacedComponent().setIsSoldered(true);
                getPlayer().setLastPlacedComponent(component);
                messageBean.setPrompt("You placed that component at" + coordinates.toString());
                send(messageBean);
            } catch (NumberFormatException e) {
                messageBean.setPrompt("Invalid input");
                send(messageBean);
            } catch (IndexOutOfBoundsException e) {
                messageBean.setPrompt("Invalid index");
                send(messageBean);
            } catch (BusyCoordinatesException | InvalidIndexException e) {
                messageBean.setPrompt(e.getMessage());
                send(messageBean);
            }
        }
    }

    //quando un player rimuove un componente non saldato gli ritorna in mano
    private void RemoveComponentCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int x;
        int y;
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        PlayerHand playerHand = getPlayerHand();
        try {
            x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
            y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
         //   messageBean.setRemovedComponentFromShip(shipComponent);
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPlayer(getPlayer()); //non é necessario rimuovere anche le coordinate
            messageBean.setPrompt("You removed the component, now is back in your hand");
            send(messageBean);
            playerFiniteStateMachine.transition(new BusyHandState(game, playerFiniteStateMachine));
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    private void RotateComponentCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        Ship ship = getPlayer().getShip();
        int x;
        int y;
        RotateDirection direction;
        int angle;
        try {
            x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
            y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
            direction = RotateDirection.valueOf(inputCommand.getAttributesMap().get("direction"));
            angle = Integer.parseInt(inputCommand.getAttributesMap().get("angle"));
            if (angle < 0 || angle > 360 || Math.floorMod(angle, 90) != 0) {
                messageBean.setPrompt("Invalid angle");
                send(messageBean);
                return;
            }
            Coordinates coordinates = new Coordinates(x, y);
            ship.rotateComponentAt(coordinates, direction, angle);
            messageBean.setPlayer(getPlayer());
            messageBean.setPrompt("You rotated the component");
        } catch (IllegalArgumentException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    @Override
    public void TimerCallBack() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean(getPlayer());
        PlayerFiniteStateMachine playerFiniteStateMachine = getPlayerFiniteStateMachine();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("Timer elapsed, your building phase has ended");
                send(messageBean);
                playerFiniteStateMachine.transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
            } else {
                messageBean.setPrompt("Timer elapsed, but you can continue building your ship");
                send(messageBean);
            }
        }
    }
}
