package it.polimi.ingsw.controller.playerController.playerstate.cards.planetCard;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

public class MovingGoodsState extends PlayerState {
/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     * In case the player to whom this {@link PlayerState} belongs is offline, it waits for the player to reconnect.
     * In case the player does not reconnect after a certain amount of time has passed, this <code>PlayerState</code> ends.
     * <p>
     * to check how long it waits for the player to reconnect before ending this <code>PlayerState</code> its used longWait.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     *                                 to check how long it waits for the player to reconnect before ending this <code>PlayerState</code>
     */
    public MovingGoodsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

    }

    /**
     * Handles the placement of a commodity from the player's temporary goods into a specific position
     * on the player's ship. The method processes the position and commodity details provided in the
     * input command and performs the placement if the input is valid.
     *
     * @param inputCommand the input command containing the index of the commodity, and the x and y
     *                     coordinates
     */
    private void placeCommodityCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();


        try {
            //0
            int indexExt = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //conversion from 1-based to 0-based
            int index = indexExt - 1;

            //1
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int x = xConverter(xExt);

            //2
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int y = yConverter(yExt);

            ArrayList<Goods> goodsList = getPlayer().getGoodsToLoad();

            //Removes the good from the temporary list
            Goods good = goodsList.get(index);
            getPlayer().getShip().addGoodAt(new Coordinates(x, y), good);
            goodsList.remove(index);
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.MOVED_GOOD, good.getColor(), xExt, yExt), messageBean);
            sendMessage(null, false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        } catch (InvalidIndexException | BusyException | EmptyCoordinatesException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Handles the removal of a commodity from the player's ship.
     * The method processes the index of the commodity and its coordinates
     * provided in the input command and performs the removal if valid.
     *
     * @param inputCommand the input command containing the index of the commodity,
     *                     and the x and y coordinates where the commodity is located.
     */
    private void removeCommodityCommand(InputCommand inputCommand) {
        Player memento = getPlayer().clone();
        try {
            //0
            int indexExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int index = indexExt - 1;

            //1
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int x = xConverter(xExt);

            //2
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int y = yConverter(yExt);

            Goods good = getPlayer().getShip().removeGoodAt(new Coordinates(x, y), index);
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.REMOVED_GOOD, good.getColor(), xExt, yExt), messageBean);
            sendMessage(null, false);
        } catch (IndexOutOfBoundsException | NumberFormatException e) {
            game.setPlayer(memento);
            logger.debug(e.getMessage() + " " + e.getStackTrace());
            sendErrorMessage("Invalid attributes", false);
        } catch (EmptyCoordinatesException | InvalidIndexException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * Handles the movement of a commodity within the player's ship.
     *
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
        Player memento = getPlayer().clone();
        try {
            //0
            int indexExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int index = indexExt - 1;

            //1
            int xStartExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int xStart = xConverter(xStartExt);

            //2
            int yStartExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int yStart = yConverter(yStartExt);

            //4
            int xEndExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
            int xEnd = xConverter(xEndExt);

            //5
            int yEndExt = Integer.parseInt(inputCommand.getAttributesList().get(4));
            int yEnd = yConverter(yEndExt);

            Goods good = getPlayer().getShip().removeGoodAt(new Coordinates(xStart, yStart), index);
            getPlayer().getShip().addGoodAt(new Coordinates(xEnd, yEnd), good);
            messageBean.setPlayer(getPlayer());
            registerEvent(LogUtils.get(EventType.MOVED_GOOD, good.getColor(), xEndExt, yEndExt), messageBean);
            sendMessage(null, false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        } catch (InvalidIndexException | BusyException | EmptyCoordinatesException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        }
    }

    /**
     * set the event of moving goods to stop.
     * a messsage update is sent to the player and the player's state is updated to the Wait State
     *
     * @param inputCommand the command is null
     */
    private void stopMovingGoodsCommand(InputCommand inputCommand) {
        registerEvent(LogUtils.get(EventType.STOP, "moving goods"), messageBean);
        sendMessage(null, true);
        handleTurn();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes connections command, the early land command, then the set (PlaceCommodity command), RM (removeCommodity command),
     * MV (moveCommodity command) and STOP (stopMovingGoodsCommand) are added to the available commands.
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.SET, "<index_on_the_card> <x> <y>"
                , "move the good from the given position to given coordinates"), this::placeCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.RM, "<index_on_cargo_bay> <x> <y>",
                "remove a good from you ship"), this::removeCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.MOVE, "<index_on_cargo_bay> <xStart> <yStart> <xEnd> <yEnd>",
                "move a good"), this::moveCommodityCommand);
        initializeCommand(new CommandDefinition(CommandName.STOP, "",
                "stop moving"), this::stopMovingGoodsCommand);
    }

    /**
     * executes the StopMovingGoods Command after a delay of 2 seconds.
     * it happens only if the player is disconnected or crashed.
     */
    @Override
    protected void automaticAction() {
        longWait();

        //Nothing to perform
        stopMovingGoodsCommand(null);
    }

}
