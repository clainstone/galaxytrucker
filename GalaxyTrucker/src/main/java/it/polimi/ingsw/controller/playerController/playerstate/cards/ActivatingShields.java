package it.polimi.ingsw.controller.playerController.playerstate.cards;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.controller.turnHandler.CombatZoneTurnHandler;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class ActivatingShields extends PlayerState {
    private final int shotCoordinate;
    private final Direction shotDirection;
    private static final Logger logger = LogManager.getLogger(CombatZoneTurnHandler.class);

    public ActivatingShields(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        shotCoordinate = getPlayer().getShotsCoordinate();
        shotDirection = getPlayer().getShotsDirection();
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.A,
                "<xShield>(4-10), <yShield>(5-9), <xBattery>(4-10), <yBattery>(5-9)",
                "activate your shields"), this::activatingShields);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop activating your shields"), this::stopActivatingShields);
    }

    @Override
    protected void automaticAction() {

    }

    private void activatingShields(InputCommand inputCommand) {
    try{

        //0
        int xShieldExt = Integer.parseInt(inputCommand.getAttributesList().get(0));
        int xShield = xConverter(xShieldExt);

        //1
        int yShieldExt = Integer.parseInt(inputCommand.getAttributesList().get(1));
        int yShield = yConverter(yShieldExt);

        //2
        int xBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(2));
        int xBattery = xConverter(xBatteryExt);

        //3
        int yBatteryExt = Integer.parseInt(inputCommand.getAttributesList().get(3));
        int yBattery = yConverter(yBatteryExt);

        getPlayer().getShip().activateShield(new Coordinates(xShield, yShield), new Coordinates(xBattery, yBattery));

        messageBean.setPlayer(getPlayer());
        sendMessage("You activated the shields at " + xShieldExt + " and " + yShieldExt);
    } catch (InvalidIndexException | EmptyCoordinatesException e) {
        sendErrorMessage(e.getMessage());
    } catch(NumberFormatException | IndexOutOfBoundsException e){}
        sendErrorMessage("Invalid attributes");
    }

    private void stopActivatingShields(InputCommand inputCommand) {
        ArrayList<Direction> protectedDirections = getPlayer().getShip().calculateProtectedDirection();
        if(protectedDirections.contains(shotDirection)){
            messageBean.setPlayer(getPlayer());
            sendMessage("Your shield worked correctly, the shot didn't hit you");
            handleTurn();
        }
        else{
            //the component got destroyed
            //Gets the coordinate of the component to be removed, this is also called in the turn handler
            Coordinates coordinates = getPlayer().getShip().isHitShot(shotDirection, shotCoordinate);
            if(coordinates!=null){
                try {
                    ShipComponent shipComponent = getPlayer().getShip().getComponentAt(coordinates);
                    shipComponent.setIsSoldered(false);
                    getPlayer().getShip().removeComponentAt(coordinates);
                    getPlayer().getShip().getShipdiscart().addComponent(shipComponent);

                    if(getPlayer().getShip().checkFragmentation()){
                        //The ship has been fragmented

                        messageBean.setPlayer(getPlayer());
                        sendMessage("You ship has been fragmented");
                        playerFiniteStateMachine.transition(PlayerStateName.FLYING_SHIP_FIX);
                    }
                    else{
                        messageBean.setPlayer(getPlayer());
                        sendMessage("Your ship has not been fragmented");
                        handleTurn();
                    }
                } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
                    logger.error("Invalid behaviour");
                }
            }else{
                logger.error("Coordinates cannot be null");
            }

        }
    }
}
