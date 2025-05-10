package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;

public class MovingGoodsState extends PlayerState {

    public MovingGoodsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);

    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.SET, "<index_on_the_planet>, <x>(1-7), <y>(1,5)"
                , "move the good from the given position to given coordinates"), this::placeCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.RM, "<index_on_cargo_bay>,<x>(1-7), <y>(1-5)",
                "remove a goods from you ship"), this::removeCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.MV, "<index_on_cargo_bay>,<xStart>(1-7), <yStart>(1-5), <xEnd>(1-7), <yEnd>(1-5)",
                "swap two goods"), this::moveCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.S, "",
                "stop moving goods"), this::stopMovingGoodsCommand);
    }

    @Override
    protected void automaticAction() {

    }


    /**
     * Handles the placement of a commodity from the player's temporary goods into a specific position
     * on the player's ship. The method processes the position and commodity details provided in the
     * input command and performs the placement if the input is valid.
     * @param inputCommand the input command containing the index of the commodity, and the x and y
     *                      coordinates
     */
    private void placeCommodityCommand(InputCommand inputCommand) {
        try{
            //0
            int index = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int x = Integer.parseInt(inputCommand.getAttributesList().get(1));

            //2
            int y = Integer.parseInt(inputCommand.getAttributesList().get(2));

            ArrayList<Goods> goodsList = getPlayer().getTemporaryGoods();
            Goods good = goodsList.remove(index);
            getPlayer().getShip().addGoodAt(new Coordinates(x,y), good);
            messageBean.setPlayer(getPlayer());
            sendMessage("You correctly placed a good from the planet to your ship");
        }catch (NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attributes");
        } catch (InvalidIndexException | BusyException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        }
    }

    /**
     * Handles the removal of a commodity from the player's ship.
     * The method processes the index of the commodity and its coordinates
     * provided in the input command and performs the removal if valid.
     * @param inputCommand the input command containing the index of the commodity,
     *                     and the x and y coordinates where the commodity is located.
     */
    private void removeCommodityCommand(InputCommand inputCommand) {
        try{
            //0
            int index = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int x = Integer.parseInt(inputCommand.getAttributesList().get(1));

            //2
            int y = Integer.parseInt(inputCommand.getAttributesList().get(2));

            getPlayer().getShip().removeGoodAt(new Coordinates(x,y), index);
            messageBean.setPlayer(getPlayer());
            sendMessage("You correctly removed a good from your ship");
        }
        catch (IndexOutOfBoundsException | NumberFormatException e){
            sendErrorMessage("Invalid attributes");
        } catch (EmptyCoordinatesException | InvalidIndexException e) {
            sendErrorMessage(e.getMessage());
        }
    }


    /**
     * Handles the movement of a commodity within the player's ship.
     * @param inputCommand containing :
     *                     1. index of the commodity to be moved,
     *                     2. x-coordinate of the start position,
     *                     3. y-coordinate of the start position,
     *                     4. x-coordinate of the end position,
     *                     5. y-coordinate of the end position.
     *                     This command successes only if the cargo bay
     *                     at xEnd, yEnd has enough space
     */
    private void moveCommodityCommand(InputCommand inputCommand) {
        try{
            //0
            int index = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            int xStart = Integer.parseInt(inputCommand.getAttributesList().get(1));

            //2
            int yStart = Integer.parseInt(inputCommand.getAttributesList().get(2));

            //4
            int xEnd = Integer.parseInt(inputCommand.getAttributesList().get(3));

            //5
            int yEnd = Integer.parseInt(inputCommand.getAttributesList().get(4));

            Goods good = getPlayer().getShip().removeGoodAt(new Coordinates(xStart, yStart), index);
            getPlayer().getShip().addGoodAt(new Coordinates(xEnd, yEnd), good);
            messageBean.setPlayer(getPlayer());
            sendMessage("You correctly moved a good inside your ship");
        }catch (NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attributes");
        } catch (InvalidIndexException | BusyException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        }
    }


    /*
    This command is used to exit from this state
     */
    private void stopMovingGoodsCommand(InputCommand inputCommand) {
        sendMessage("You stopped moving goods from your ship");
        handleTurn();
    }

}
