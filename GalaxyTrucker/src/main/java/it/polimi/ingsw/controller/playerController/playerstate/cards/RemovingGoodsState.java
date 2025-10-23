package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.LoadType;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * Represents the state where the player is tasked with
 * removing goods from his ship. This state focuses on handling the removal of specified
 * goods based on their value (needs to be removed only the most valuable goods).
 */
public class RemovingGoodsState extends PlayerState {

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor that also checks if the player is online.
     *
     * @param game                     the current {@link Game} being played
     * @param playerFiniteStateMachine the {@link PlayerFiniteStateMachine} associated with the player to whom this <code>PlayerState</code> belongs
     * @param playerStateName          the name of the current <code>PlayerState</code>, as a {@link PlayerStateName} enum.
     */
    public RemovingGoodsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();

    }

    /**
     * Removes a specific good located in a designated cargo bay of the player's ship.
     * The command verifies if the chosen ship component is a cargo bay and whether the good
     * is flagged for removal
     *
     * @param inputCommand the input command containing the details for the removal operation
     */
    private void removeGoodCommand(InputCommand inputCommand) {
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

            ShipComponent shipComponent = getPlayer().getShip().getComponentAt(new Coordinates(x, y));
            if (shipComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) shipComponent;
                Goods good = cargoBay.getGood(index);

                if (getPlayer().getMostValuableGoods().contains(good)) {
                    getPlayer().removeGoodToBeRemoved(good);
                    getPlayer().getShip().removeGoodAt(new Coordinates(x, y), index);
                    messageBean.setPlayer(getPlayer());
                    registerEvent(LogUtils.get(EventType.REMOVED_GOOD, good.getColor(), xExt, yExt), messageBean);
                    if (getPlayer().getMostValuableGoods().isEmpty()) {
                        registerEvent(LogUtils.get(EventType.STOP, "removing goods"), messageBean);
                        sendMessage(null, true);
                        handleTurn();
                    } else {
                        sendMessage(null, false);
                    }
                } else {
                    game.setPlayer(memento);
                    sendErrorMessage("This is not one of your most valuable good", false);
                }

            } else {
                game.setPlayer(memento);
                sendErrorMessage("Chosen ship component is not a Cargo bay", false);
            }

        } catch (InvalidIndexException | EmptyCoordinatesException e) {
            game.setPlayer(memento);
            sendErrorMessage(e.getMessage(), false);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            game.setPlayer(memento);
            sendErrorMessage("Invalid attributes", false);
        }
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initializes the PlayerState's default commands, it also adds the RM command (removeGoodCommand).
     */
    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<index> <x> <y>", "remove a good"), this::removeGoodCommand);
    }

    /**
     * automatically removes the most valuable goods from the player ships.
     * it happens only if the player is disconnected or crashed.
     * the player State is then set to Wait State.
     */
    @Override
    protected void automaticAction() {
        //Removes all goods
        ArrayList<Coordinates> goodsRemoved = getPlayer().getShip().removeGoods(getPlayer().getMostValuableGoods());
        for (Coordinates coordinates : goodsRemoved) {
            registerEvent(LogUtils.get(EventType.REMOVED_GOOD, xConverterReverse(coordinates.getX()), yConverterReverse(coordinates.getY())), messageBean);
        }
        registerEvent(LogUtils.get(EventType.STOP, "removing goods"), messageBean);
        messageBean.setPlayer(getPlayer());
        sendMessage(null, true);
        handleTurn();
    }


}
