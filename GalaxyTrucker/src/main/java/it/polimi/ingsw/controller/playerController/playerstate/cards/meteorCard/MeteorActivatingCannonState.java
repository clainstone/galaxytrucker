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
import it.polimi.ingsw.model.Ship.Ship;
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

    /**
     * Stops the activation process of the cannons by determining if a shot has hit a target,
     * if the ship is protected by active cannons.
     * @param inputCommand the command received.
     */
    private void stopActivatingCannons(InputCommand inputCommand) {
        try {

            //Gets the protected coordinate by cannons given the direction of the meteor
            ArrayList<Integer> protectedCoordinates = getPlayer().getShip().calcCannonProtectedCoordinates(shotDirection);

            //Gets the coordinate of the component that could be hit.
            Coordinates coordinates = getPlayer().getShip().isHitShot(shotDirection, shotCoordinate);
            if(coordinates!=null){
                //OK
                ShipComponent shipComponent = getPlayer().getShip().getComponentAt(coordinates);
                if(protectedCoordinates.contains(shotCoordinate)){
                   //Cannon worked correctly and destroyed the meteor.
                    messageBean.setPlayer(getPlayer());
                    sendMessage("Your ship has not been hit");
                    handleTurn();
                }

                else{
                    //KO
                    shipComponent.setIsSoldered(false);
                    getPlayer().getShip().removeComponentAt(coordinates);
                    getPlayer().getShip().getShipdiscart().addComponent(shipComponent);
                    messageBean.setPlayer(getPlayer());
                    if(getPlayer().getShip().checkFragmentation()){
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
        catch(InvalidIndexException | EmptyCoordinatesException | SolderedComponentException e) {
            logger.error("This should not happen");
        }
    }



    @Override
    protected void automaticAction() {

    }
}
