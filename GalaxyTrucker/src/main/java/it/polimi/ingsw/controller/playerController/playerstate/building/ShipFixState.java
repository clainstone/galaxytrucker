package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.model.Player.PlayerHand;

public class ShipFixState extends PlayerState {

    public ShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine){
        super(game, playerFiniteStateMachine);
        setName("SHIP_FIX");
        MessageBean messageBean = new MessageBean(getPlayer());
        grantCommand("REMOVE_COMPONENT", this::RemoveComponentCommand);
        messageBean.addCommand("REMOVE_COMPONENT");
        grantCommand("STOP", this::StopRemovingComponentsCommand);
        messageBean.addCommand("STOP");
        messageBean.setPrompt("Remove tiles that are generating errors in your ship");
        send(messageBean);
    }


    private void RemoveComponentCommand(InputMessage inputMessage) {
        int x;
        int y;
        MessageBean messageBean = new MessageBean(getPlayer());
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        ShipDiscart shipDiscart = ship.getShipdiscart();
        PlayerHand playerHand = getPlayerHand();
        try {
            x = Integer.parseInt(inputMessage.getAttributesMap().get("x"));
            y = Integer.parseInt(inputMessage.getAttributesMap().get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            messageBean.setRemovedComponentDuringShipFix(shipComponent);
            //it's not necessary to send a serialized copy of the shipDiscart. Looking at the message bean they can update their local ship discart automatically
            shipDiscart.addComponent(shipComponent);
            messageBean.setPrompt("You removed the component, now has been placed in your ship discard");
            send(messageBean);
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }
    private void StopRemovingComponentsCommand(InputMessage inputMessage) {
        playerFiniteStateMachine.transition(new ShipCheckState(game, playerFiniteStateMachine));
    }
}
