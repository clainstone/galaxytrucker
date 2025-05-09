package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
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
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EmptyHandState extends PlayerState {

    public EmptyHandState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }


    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.DC,
                "",
                new ArrayList<>(),
                "draw a covered tile"), this::DrawCoveredCardCommand);

        initializeCommand(new CommandDefinition(CommandName.DU,
                "<index>(1-156)",
                new ArrayList<>(List.of("index")),
                "draw an uncovered tile"), this::DrawUncoveredCardCommand);

        initializeCommand(new CommandDefinition(CommandName.PR,
                "<index>(1-4)",
                new ArrayList<>(List.of("index")),
                "place your rocket"), this::PlaceRocketCommand);

        initializeCommand(new CommandDefinition(CommandName.PP,
                "<index>(1-3)",
                new ArrayList<>(List.of("index")),
                "peek a pile of cards"), this::PeekPileOfCardsCommand);

        initializeCommand(new CommandDefinition(CommandName.PBC,
                "<index>(1-2), <x>(1-7), <y>(1-5)",
                new ArrayList<>(List.of("index, x, y")),
                "place a booked component"), this::PlaceBookedComponentCommand);

        initializeCommand(new CommandDefinition(CommandName.RM,
                "<x>(1-7), <y>(1-5)",
                new ArrayList<>(List.of("x, y")),
                "remove a component"), this::RemoveComponentCommand);

        initializeCommand(new CommandDefinition(CommandName.RT,
                "<x>(1-7), <y>(1-5), <direction>(cw|ccw), <angle>(90|180|270)",
                new ArrayList<>(List.of("x, y, direction, angle")),
                "rotate component"), this::RotateComponentCommand);

        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                new ArrayList<>(),
                "start the timer"), this::StartNewTimerCommand);

    }


    @Override
    protected void automaticAction() {
        //nothing to perform if the player is disconnected
    }

    /**
     * Executes the logic for drawing a covered card from the component pool.
     * The method updates the player's state and sends appropriate messages based
     * on the outcome of the action. If the component pool is empty, an exception
     * is handled to notify the player.
     *
     * @param inputCommand the input command containing the parameters for executing the draw action
     */
    private void DrawCoveredCardCommand(InputCommand inputCommand) {
        ComponentPool componentPool = game.getFlightBoard().getComponentPool();
        Player player = getPlayer();
        try {
            ShipComponent shipComponent = componentPool.uncoverCoveredComponent();
            player.setLastPlacedComponent(shipComponent);
            player.getPlayerHand().setCurrentTile(shipComponent);
            messageBean.setPrompt("You have uncovered " + shipComponent.getName() + " tile");
            messageBean.setPlayer(player);
            messageBean.setDrawnCoveredTile(shipComponent);
            send(messageBean);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (EmptyComponentPoolException e) {
            messageBean.setPrompt(e.getMessage());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }

    /**
     * Executes the action for drawing an uncovered card from the component pool.
     * This method retrieves the specified card based on an index provided in the input command,
     * updates the player's hand with the drawn card.
     * If the provided index is invalid or if an error occurs during the process, corresponding error
     * messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes for executing the draw action,
     *                     including the "index" key specifying the position of the component.
     */
    private void DrawUncoveredCardCommand(InputCommand inputCommand) {
        ComponentPool componentPool = game.getFlightBoard().getComponentPool();
        Player player = getPlayer();
        int index;
        try {
            HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
            index = Integer.parseInt(attributesMap.get("index"));
            ShipComponent shipComponent = componentPool.removeUncoveredComponent(index);
            PlayerHand playerHand = player.getPlayerHand();
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPrompt("You catch " + shipComponent.getName() + " tile");
            messageBean.setPlayer(player);
            messageBean.setDrawnUncoveredTile(shipComponent);
            player.setLastPlacedComponent(shipComponent);
            send(messageBean);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt(e.getMessage());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid index");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }

    /**
     * Executes the logic for peeking at a pile of cards on the flight board.
     * This method determines which deck the player intends to peek at based
     * on the provided input, validates the action, and updates the game state accordingly.
     * If the game state does not allow the action or if invalid parameters are provided,
     * appropriate error messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes for executing the peek action.
     */
    private void PeekPileOfCardsCommand(InputCommand inputCommand) {
        Ship ship = game.getShipByPlayer(getPlayer());
        if (ship.getNumOfComponents() > 0) {
            HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
            FlightBoard flightBoard = game.getFlightBoard();
            int whichDeck;
            try {
                whichDeck = Integer.parseInt(attributesMap.get("index"));
                GameContextBean gameContextBean = game.getGameContextBean();
                String playerNick = playerFiniteStateMachine.getPlayerName();
                synchronized (gameContextBean) {
                    if (whichDeck == 1) {
                        if (gameContextBean.getFirstDeckHolder() == null) {
                            gameContextBean.setFirstDeckHolder(playerNick);
                            getPlayer().solderLastPlacedComponent();
                            SmallDeck smallDeck = flightBoard.getFirstDeck();
                            PlayerHand playerHand = getPlayer().getPlayerHand();
                            playerHand.setWatchedSmallDeck(smallDeck);
                            messageBean.setPlayer(getPlayer());
                            messageBean.setGameContextBean(gameContextBean);
                            send(messageBean);
                            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                        } else {
                            messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                            send(messageBean);
                        }
                    } else if (whichDeck == 2) {
                        if (gameContextBean.getSecondDeckHolder() == null) {
                            gameContextBean.setSecondDeckHolder(playerNick);
                            getPlayer().solderLastPlacedComponent();
                            SmallDeck smallDeck = flightBoard.getSecondDeck();
                            getPlayer().getPlayerHand().setWatchedSmallDeck(smallDeck);
                            messageBean.setPlayer(getPlayer());
                            messageBean.setGameContextBean(gameContextBean);
                            send(messageBean);
                            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                        } else {
                            messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                            send(messageBean);
                        }
                    } else if (whichDeck == 3) {
                        if (gameContextBean.getThirdDeckHolder() == null) {
                            gameContextBean.setThirdDeckHolder(playerNick);
                            getPlayer().solderLastPlacedComponent();
                            SmallDeck smallDeck = flightBoard.getThirdDeck();
                            getPlayer().getPlayerHand().setWatchedSmallDeck(smallDeck);
                            messageBean.setPlayer(getPlayer());
                            messageBean.setGameContextBean(gameContextBean);
                            send(messageBean);
                            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
                        } else {
                            messageBean.setPrompt("You can't watch now this deck, is being watched by another player");
                            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                            send(messageBean);
                        }
                    } else if (whichDeck == 4) {
                        messageBean.setPrompt("You can't watch the fourth deck, is not permitted");
                        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                        send(messageBean);
                        return;
                    } else {
                        messageBean.setPrompt("Invalid parameter value, there are only 4 decks on the board");
                        send(messageBean);
                        messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                messageBean.setPrompt("Invalid attribute type");
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                send(messageBean);
                return;
            }

        } else {
            messageBean.setPrompt("You cant hold a deck, you didn't place any component on your ship");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }


    /**
     * Executes the action of placing a booked ship component at a specified position on the player's ship.
     * The method removes the specified component from the player's discard pile (ShipDiscard) and places
     * it at the given coordinates on the player's ship. If the input is invalid or the operation fails,
     * appropriate error messages are sent to the player.
     *
     * @param inputCommand the input command containing attributes
     */
    private void PlaceBookedComponentCommand(InputCommand inputCommand) {
        int whichComponent;
        int x;
        int y;
        ShipDiscart shipDiscart = game.getShipByPlayer(getPlayer()).getShipdiscart();
        Ship ship = getPlayer().getShip();
        try {
            whichComponent = Integer.parseInt(inputCommand.getAttributesMap().get("index"));
            whichComponent--;
            x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
            x--;
            y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
            y--;
            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent component = shipDiscart.removeComponent(whichComponent);
            ship.setComponentAt(coordinates, component);
            getPlayer().setLastPlacedComponent(component);
            messageBean.setPlayer(getPlayer());
            send(messageBean);
        } catch (NumberFormatException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (IndexOutOfBoundsException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid index");
            send(messageBean);
        } catch (BusyCoordinatesException | InvalidIndexException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }

    }

    /**
     * Removes a ship component from the specified coordinates on the player's ship and places it back
     * into the player's hand.
     *
     * @param inputCommand the input command containing attributes for executing the remove action,
     *                     including the "x" and "y" coordinates specifying the component's position
     */
    private void RemoveComponentCommand(InputCommand inputCommand) {
        int x;
        int y;
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        PlayerHand playerHand = getPlayer().getPlayerHand();
        try {
            x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
            y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            playerHand.setCurrentTile(shipComponent);
            messageBean.setPlayer(getPlayer()); //non é necessario rimuovere anche le coordinate
            messageBean.setPrompt("You removed the component, now is back in your hand");
            send(messageBean);
            playerFiniteStateMachine.transition(PlayerStateName.BUSY_HAND);
        } catch (NumberFormatException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    /**
     * Executes the action of rotating a ship component at a specified position on the player's ship.
     * This method reads the attributes from the provided input command, including the coordinates
     * of the component, the rotation direction, and the angle. It validates the input and performs
     * the rotation operation if valid.
     * @param inputCommand the input command containing attributes for executing the rotation action,
     *                     including:
     *                     - "x": the x-coordinate of the component to rotate.
     *                     - "y": the y-coordinate of the component to rotate.
     *                     - "direction": the direction of rotation .
     *                     - "angle": the angle of rotation (must be a multiple of 90 and within the range 0-360).
     */
    private void RotateComponentCommand(InputCommand inputCommand) {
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
                messageBean.setStatusCode(StatusCode.BAD_REQUEST);
                messageBean.setPrompt("Invalid angle");
                send(messageBean);
            } else {
                Coordinates coordinates = new Coordinates(x, y);
                ship.rotateComponentAt(coordinates, direction, angle);
                messageBean.setPlayer(getPlayer());
                messageBean.setPrompt("You rotated the component");
            }
        } catch (IllegalArgumentException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    private void PlaceRocketCommand(InputCommand inputCommand) {
        try {
            int position = Integer.parseInt(inputCommand.getAttributesMap().get("index"));
            game.getFlightBoard().setStartingPos(getPlayer(), position);
            messageBean.setFlightBoard(game.getFlightBoard());
            send(messageBean);
            //non va bene, questo é un compito da gestore turni
            //si chiama il turno al gestore, il gestore esegue la check ship, poi imposta gli stati ai giocatori se ci sono problemi
            playerFiniteStateMachine.transition(new ShipCheckState(game, playerFiniteStateMachine));
        } catch (NumberFormatException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (InvalidIndexException | AlreadyTakenPositionException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }


    @Override
    public void timerCallBack() {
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
