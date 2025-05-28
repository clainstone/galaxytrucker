package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.CargoBay;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.LoadType;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;

public class RemovingGoodsState extends PlayerState {

    private final ArrayList<Goods> goodsToBeRemoved;

    public RemovingGoodsState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        goodsToBeRemoved = getPlayer().getMostValuableGoods();
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.RM, "<index>,<x>(4-10), <y>(5-9)", "remove a good"), this::removeGoodCommand);
    }

    private void removeGoodCommand(InputCommand inputCommand) {
        try{

            //0
            int indexExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
            int index = indexExt - 1;

            //1
            int xExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
            int x = xConverter(xExt);

            //2
            int yExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
            int y = yConverter(yExt);

            ShipComponent shipComponent = getPlayer().getShip().getComponentAt(new Coordinates(x,y));
            if(shipComponent.getLoadType().equals(LoadType.GOODS)){
                CargoBay cargoBay = (CargoBay) shipComponent;
                Goods good = cargoBay.getGood(index);

                if(goodsToBeRemoved.contains(good)){
                    getPlayer().removeGoodToBeRemoved(good);
                    getPlayer().getShip().removeGoodAt(new Coordinates(x,y), index);
                    messageBean.setPlayer(getPlayer());
                    sendMessage("You removed good at" + new Coordinates(x,y));
                    if(goodsToBeRemoved.isEmpty()){
                        handleTurn();
                    }
                }
                else{
                    sendMessage("This not a most valuable good");
                }

            }
            else{
                sendErrorMessage("Chosen ship component is not a Cargo bay");
            }

        }
        catch  (InvalidIndexException | EmptyCoordinatesException e) {
            sendErrorMessage(e.getMessage());
        } catch(NumberFormatException | IndexOutOfBoundsException e){
            sendErrorMessage("Invalid attributes");
        }
    }

    @Override
    protected void automaticAction() {

    }
}
