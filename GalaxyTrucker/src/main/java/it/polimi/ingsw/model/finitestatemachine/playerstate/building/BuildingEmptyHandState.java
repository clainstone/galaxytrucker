package it.polimi.ingsw.model.finitestatemachine.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.RotateDirection;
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
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        messageBean.setTriggerTimer(true); //triggera il timer nelle gui/tui locali player: il timer remoto non invia continuamente aggiornamenti a quelli locali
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

    private void DrawCoveredCardCommand(InputMessage inputMessage) {
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayer();
        GameContextBean gameContextBean = game.getGameContextBean();
        MessageBean messageBean = new MessageBean(player);
        synchronized (componentPool) {
            ArrayList<ShipComponent> coveredTiles = componentPool.getCoveredTiles();
            if (coveredTiles.isEmpty()) {
                messageBean.setPrompt("There are no covered tiles");
                send(messageBean);
                return;
            } else {
                ShipComponent shipComponent = componentPool.uncoverCoveredComponent();
                ShipComponent lastComponentTaken = gameContextBean.getLastPlacedComponentByAPlayer(player.getNickname());
                if (lastComponentTaken != null) lastComponentTaken.setIsSoldered(true);
                PlayerHand playerHand = player.getPlayerHand();
                playerHand.setCurrentTile(shipComponent);
                messageBean.setPrompt("You have uncovered " + shipComponent.getName() + " tile");
                messageBean.setPlayerHand(playerHand);
                messageBean.setDrawnCoveredTile(shipComponent);
                send(messageBean);
            }
            playerFiniteStateMachine.transition(new BuildingBusyHandState(getGame(), getPlayerFiniteStateMachine())); //attento a non riprendere il lock
        }
    }

    private void DrawUncoveredCardCommand(InputMessage inputMessage) {
        FlightBoard flightBoard = getGame().getFlightBoard();
        ComponentPool componentPool = flightBoard.getComponentPool();
        Player player = getPlayer();
        MessageBean messageBean = new MessageBean(player);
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
                    HashMap<String, String> attributesMap = inputMessage.getAttributesMap();
                    index = Integer.parseInt(attributesMap.get("index"));
                    try {
                        ShipComponent shipComponent = componentPool.removeUncoveredComponent(index);
                        PlayerHand playerHand = player.getPlayerHand();
                        playerHand.setCurrentTile(shipComponent);
                        messageBean.setPrompt("You catch " + shipComponent.getName() + " tile");
                        messageBean.setPlayerHand(playerHand);
                        messageBean.setDrawnUncoveredTile(shipComponent);
                        ShipComponent lastComponentTaken = gameContextBean.getLastPlacedComponentByAPlayer(player.getNickname());
                        if (lastComponentTaken != null) lastComponentTaken.setIsSoldered(true);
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
        send(messageBean); //se hai una carta, mazzo in mano non puoi decidere di fermare la costruzione della nave, devi prima posarlo
        getPlayerFiniteStateMachine().transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }

    private void PeekPileOfCardsCommand(InputMessage inputMessage) {
        Ship ship = game.getShipByPlayer(getPlayer());
        MessageBean messageBean = new MessageBean(getPlayer());
        if (ship.getShipgrid().getNumOfComponents() > 0) {
            HashMap<String, String> attributesMap = inputMessage.getAttributesMap();

            FlightBoard flightBoard = getGame().getFlightBoard();
            int whichDeck;
            try {
                whichDeck = Integer.parseInt(attributesMap.get("index"));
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
                        ShipComponent lastPlacedShipComponent = gameContextBean.getLastPlacedComponentByAPlayer(getPlayerNick());
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getFirstDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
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
                        ShipComponent lastPlacedShipComponent = gameContextBean.getLastPlacedComponentByAPlayer(getPlayerNick());
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getSecondDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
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
                        ShipComponent lastPlacedShipComponent = gameContextBean.getLastPlacedComponentByAPlayer(getPlayerNick());
                        lastPlacedShipComponent.setIsSoldered(true);
                        SmallDeck smallDeck = flightBoard.getThirdDeck();
                        PlayerHand playerHand = getPlayer().getPlayerHand();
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
            getPlayerFiniteStateMachine().transition(new BuildingBusyHandState(getGame(), getPlayerFiniteStateMachine()));
        } else {
            messageBean.setPrompt("You cant hold a deck, you didn't place any component on your ship");
            send(messageBean);
        }
    }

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

    private void PlaceBookedComponentCommand(InputMessage inputMessage) {
        int whichComponent;
        int x;
        int y;
        ShipDiscart shipDiscart = getShipDiscart();
        MessageBean messageBean = new MessageBean(getPlayer());
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        if (shipDiscart.isEmpty()) {
            messageBean.setPrompt("You don't have any component on your shipDiscart");
            send(messageBean);
            return;
        } else {
            try {
                whichComponent = Integer.parseInt(inputMessage.getAttributesMap().get("index")); //
                x = Integer.parseInt(inputMessage.getAttributesMap().get("x"));
                y = Integer.parseInt(inputMessage.getAttributesMap().get("y"));
                Coordinates coordinates = new Coordinates(x, y);
                ShipComponent component = shipDiscart.removeComponent(whichComponent);
                component.setCoordinates(coordinates);
                messageBean.setShipDiscart(shipDiscart);
                ship.setComponentAt(coordinates, component);
                messageBean.setNewlyPlacedComponent(component);
                synchronized (gameContextBean) {
                    gameContextBean.addLastPlacedComponent(getPlayer().getNickname(), component);
                }
                send(messageBean);
            } catch (NumberFormatException e) {
                messageBean.setPrompt("Invalid input");
                send(messageBean);
            } catch (IndexOutOfBoundsException e) {
                messageBean.setPrompt("Invalid index");
                send(messageBean);
            } catch (BusyCoordinatesException | InvalidCoordinatesException e) {
                messageBean.setPrompt(e.getMessage());
                send(messageBean);
            }
        }
    }

    //quando un player rimuove un componente non saldato gli ritorna in mano
    private void RemoveComponentCommand(InputMessage inputMessage) {
        int x;
        int y;
        MessageBean messageBean = new MessageBean(getPlayer());
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        PlayerHand playerHand = getPlayerHand();
        try {
            x = Integer.parseInt(inputMessage.getAttributesMap().get("x"));
            y = Integer.parseInt(inputMessage.getAttributesMap().get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            messageBean.setRemovedComponentFromShip(shipComponent);
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPlayerHand(playerHand); //non é necessario rimuovere anche le coordinate
            messageBean.setPrompt("You removed the component, now is back in your hand");
            send(messageBean);
            playerFiniteStateMachine.transition(new BuildingBusyHandState(game, playerFiniteStateMachine));
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidCoordinatesException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    private void RotateComponentCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        Ship ship = getPlayer().getShip();
        int x;
        int y;
        RotateDirection direction;
        int angle;
        try {
            x = Integer.parseInt(inputMessage.getAttributesMap().get("x"));
            y = Integer.parseInt(inputMessage.getAttributesMap().get("y"));
            direction = RotateDirection.valueOf(inputMessage.getAttributesMap().get("direction"));
            angle = Integer.parseInt(inputMessage.getAttributesMap().get("angle"));
            if (angle < 0 || angle > 360 || Math.floorMod(angle, 90) != 0) {
                messageBean.setPrompt("Invalid angle");
                send(messageBean);
                return;
            }
            Coordinates coordinates = new Coordinates(x, y);
            ship.rotateComponentAt(coordinates, direction, angle);
            messageBean.setRotatedComponentFromShip(ship.getComponentAt(coordinates));
            messageBean.setPrompt("You rotated the component");
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidCoordinatesException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }


    public void TimerCallBack() {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean(getPlayer());
        PlayerFiniteStateMachine playerFiniteStateMachine = getPlayerFiniteStateMachine();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("Timer elapsed, your building phase has ended");

            } else {
                messageBean.setPrompt("Timer elapsed, but you can continue building your ship");
                send(messageBean);
            }
        }
        send(messageBean);
        playerFiniteStateMachine.transition(new PlacingRocketState(getGame(), getPlayerFiniteStateMachine()));
    }
}
