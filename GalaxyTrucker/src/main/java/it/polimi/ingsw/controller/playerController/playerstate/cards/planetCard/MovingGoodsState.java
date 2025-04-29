package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Planet;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.*;

import java.util.ArrayList;
import java.util.HashMap;

public class MovingGoodsState extends PlayerState {

    private ArrayList<CargoBay> cargoBayList;

    public MovingGoodsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        cargoBayList = getPlayer().getShip().getCargoBays();
        setName("MOVING_GOODS_STATE", messageBean);
        grantCommand("PLACE", this::PlaceCommodityCommand);
        messageBean.addCommand("PLACE");
        grantCommand("REMOVE", this::RemoveCommodityCommand);
        messageBean.addCommand("REMOVE");
        grantCommand("MOVE", this::MoveCommodityCommand);
        messageBean.addCommand("MOVE");
        grantCommand("STOP", this::MoveCommodityCommand);
        messageBean.addCommand("STOP");
        messageBean.setPrompt("Now you can load commodities on your ship from the chosen planet");
        send(messageBean);
    }


    /*
    This command is used to place a commodity from chosen planet to player ship. If the cargo bay is full the command is stopped
     */
    private void PlaceCommodityCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int indexOnTheCard, x, y;
        HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
        Planet planet = getPlayer().getChosenPlanet();
        Ship ship = getPlayer().getShip();
        try {
            indexOnTheCard = Integer.parseInt(attributesMap.get("indexOnTheCard"));
            x = Integer.parseInt(attributesMap.get("x"));
            y = Integer.parseInt(attributesMap.get("y"));
            Goods goodFromPlanet = planet.getGood(indexOnTheCard);
            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent shipComponent = ship.getComponentAt(coordinates);
            //OK
            if (shipComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) shipComponent;
                //KO
                if (goodFromPlanet.getColor().equals(GoodsColor.RED) && !cargoBay.getCargoHoldType().equals(CargoHoldType.SPECIAL)) {
                    messageBean.setPrompt("You can't put a red good inside a normal cargo bay");
                    send(messageBean);
                    return;
                }
                //KO
                else if (cargoBay.getGoods().size() == cargoBay.getCapacity()) {
                    messageBean.setPrompt("Cargo bay at given coordinates is full");
                    send(messageBean);
                    return;
                }
                //OK
                else {
                    planet.removeGood(indexOnTheCard);
                    cargoBay.addGoods(goodFromPlanet);
                    messageBean.setPlayer(getPlayer());
                    send(messageBean);
                    return;
                }
            }
            //KO
            else {
                messageBean.setPrompt("Component at given coordinates is not a cargo bay");
                send(messageBean);
                return;
            }
        }
        //KO
        catch (NumberFormatException e) {
            messageBean.setPrompt("Please enter valid parameters");
            send(messageBean);
            return;
        }
        //KO
        catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt("Please enter a valid index of a good on the planet that you have chosen");
            send(messageBean);
            return;
        }
        //KO
        catch (InvalidIndexException | EmptyCoordinatesException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }

    /*
    This command is used to remove a commodity from your ship and lose it forever
     */
    private void RemoveCommodityCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int index, x, y;
        HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
        Ship ship = getPlayer().getShip();
        try {
            index = Integer.parseInt(attributesMap.get("index"));
            x = Integer.parseInt(attributesMap.get("x"));
            y = Integer.parseInt(attributesMap.get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            ShipComponent shipComponent = ship.getComponentAt(coordinates);
            //OK
            if (shipComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) shipComponent;
                cargoBay.removeGoods(index);
                messageBean.setPlayer(getPlayer());
            }
            //KO
            else {
                messageBean.setPrompt("Component at given coordinates is not a cargo bay");
            }
            send(messageBean);
            return;
        }
        //KO
        catch (NumberFormatException e) {
            messageBean.setPrompt("Please enter valid parameters");
            send(messageBean);
            return;
        }
        //KO
        catch (InvalidIndexException | EmptyCoordinatesException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
            return;
        }
        //KO
        catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt("Please enter a valid index");
            send(messageBean);
            return;
        }
    }


    /*
     * This command is used to move commodities inside your ship from a starting
     * position x,y to an end position x', y'.
     */
    private void MoveCommodityCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int index, xStart, yStart, xEnd, yEnd;
        HashMap<String, String> attributesMap = inputCommand.getAttributesMap();
        Ship ship = getPlayer().getShip();
        try {
            index = Integer.parseInt(attributesMap.get("index"));
            xStart = Integer.parseInt(attributesMap.get("xStart"));
            yStart = Integer.parseInt(attributesMap.get("yStart"));
            xEnd = Integer.parseInt(attributesMap.get("xEnd"));
            yEnd = Integer.parseInt(attributesMap.get("yEnd"));
            Coordinates coordinatesStart = new Coordinates(xStart, yStart);
            Coordinates coordinatesEnd = new Coordinates(xEnd, yEnd);
            ShipComponent shipComponentStart = ship.getComponentAt(coordinatesStart);
            ShipComponent shipComponentEnd = ship.getComponentAt(coordinatesEnd);
            if (shipComponentStart.getLoadType().equals(LoadType.GOODS) && shipComponentEnd.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBayStart = (CargoBay) shipComponentStart;
                CargoBay cargoBayEnd = (CargoBay) shipComponentEnd;
                Goods goodToMove = cargoBayStart.getGood(index);
                //KO
                if (!cargoBayEnd.hasFreeSpace()) {
                    messageBean.setPrompt("Destination cargo bay has no free space");
                    send(messageBean);
                    return;
                }
                //KO
                else if (goodToMove.getColor().equals(GoodsColor.RED) && !cargoBayEnd.getCargoHoldType().equals(CargoHoldType.SPECIAL)) {
                    messageBean.setPrompt("You can't move a red good inside a non special cargo bay");
                    send(messageBean);
                    return;
                }
                //OK
                else {
                    cargoBayStart.removeGood(index);
                    cargoBayEnd.addGoods(goodToMove);
                    messageBean.setPlayer(getPlayer());
                    send(messageBean);
                    return;
                }
            }
        }
        //KO
        catch (NumberFormatException e) {
            messageBean.setPrompt("Please enter valid parameters");
            send(messageBean);
            return;
        }
        //KO
        catch (InvalidIndexException | EmptyCoordinatesException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
        //KO
        catch (IndexOutOfBoundsException e) {
            messageBean.setPrompt("Please enter a valid index");
        }
    }


    /*
    This command is used to exit from this state
     */
    private void StopMovingGoodsCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        messageBean.setPrompt("You decided to stop moving goods");
        send(messageBean);
        getCommandMap().clear();
        getTurnHandler().handleTurn();
        return;
    }

}
