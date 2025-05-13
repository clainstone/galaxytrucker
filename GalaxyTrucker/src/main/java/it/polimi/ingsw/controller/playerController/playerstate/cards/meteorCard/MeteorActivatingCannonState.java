package it.polimi.ingsw.controller.playerController.playerstate.cards.meteorCard;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.components.Cannon;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.components.SideType;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

import java.util.ArrayList;

public class MeteorActivatingCannonState extends PlayerState {
    private final Direction shotDirection;
    private final int shotCoordinate;


    public MeteorActivatingCannonState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        shotCoordinate = getPlayer().getShotsCoordinate();
        shotDirection = getPlayer().getShotsDirection();
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.AC,
                "<xCannon>(4-10), <yCannon>(5-9), <xBattery>(4-10), <yBattery>(5-9)",
                "activate your cannons"), this::activateCannonCommand);
        initializeCommand(new CommandDefinition(CommandName.ST,
                "",
                "stop activating your cannons"), this::stopActivatingCannons);
    }

    private void stopActivatingCannons(InputCommand inputCommand) {
        try {
            ArrayList<Direction> protectedDirections = getPlayer().getShip().calcCannonProtectedDirections();
            Coordinates coordinates = getPlayer().getShip().isHitShot(shotDirection, shotCoordinate);
            if (shotDirection.equals(Direction.TOP)) {
                if (coordinates != null) {

                    ShipComponent shipComponent = getPlayer().getShip().getComponentAt(coordinates);
                    if (shipComponent.getNorth().getType().equals(SideType.CANNON_HEAD)) {
                        Cannon cannon = (Cannon) shipComponent;
                        if (cannon.isDouble() && cannon.isActive()) {
                            survived();
                        } else if (!cannon.isDouble()) {
                            survived();
                        } else {
                            shipComponent.setIsSoldered(false);
                            getPlayer().getShip().removeComponentAt(coordinates);
                            getPlayer().getShip().getShipdiscart().addComponent(shipComponent);
                            messageBean.setPlayer(getPlayer());
                            if (getPlayer().getShip().checkFragmentation()) {
                                fragmentationLogic();
                            } else {
                                messageBean.setPlayer(getPlayer());
                                sendMessage("Your ship has not been fragmented");
                                handleTurn();
                            }
                        }

                    } else {
                        shipComponent.setIsSoldered(false);
                        getPlayer().getShip().removeComponentAt(coordinates);
                        getPlayer().getShip().getShipdiscart().addComponent(shipComponent);
                        messageBean.setPlayer(getPlayer());
                        if (getPlayer().getShip().checkFragmentation()) {
                            fragmentationLogic();
                        } else {
                            messageBean.setPlayer(getPlayer());
                            sendMessage("Your ship has not been fragmented");
                            handleTurn();
                        }
                    }

                } else {
                    logger.error("Invalid behaviour");
                }
            } else {
                if(coordinates != null) {
                    if(protectedDirections.contains(shotDirection)){
                        messageBean.setPlayer(getPlayer());
                        sendMessage("Your shield worked correctly, the shot didn't hit you");
                        handleTurn();
                    }
                    else{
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
                    }
                }
                else{
                    logger.error("Invalid behaviour");
                }
            }

        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            logger.error("Invalid behaviour");
        }
    }

    private void fragmentationLogic() {
        sendMessage("You ship has been fragmented");
        playerFiniteStateMachine.transition(PlayerStateName.FLYING_SHIP_FIX);
    }

    private void survived() {
        messageBean.setPlayer(getPlayer());
        sendMessage("Your ship has not been fragmented");
        handleTurn();
    }

    @Override
    protected void automaticAction() {

    }
}
