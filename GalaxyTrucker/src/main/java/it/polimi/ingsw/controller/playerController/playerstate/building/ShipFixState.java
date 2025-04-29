package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.SolderedComponentException;
import it.polimi.ingsw.messages.InputCommand;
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
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("SHIP_FIX", messageBean);
        grantCommand("REMOVE_COMPONENT", this::RemoveComponentCommand);
        messageBean.addCommand("REMOVE_COMPONENT");
        grantCommand("STOP", this::StopRemovingComponentsCommand);
        messageBean.addCommand("STOP");
        messageBean.setPrompt("Remove tiles that are generating errors in your ship");
        send(messageBean);
    }


    private void RemoveComponentCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        int x;
        int y;
        GameContextBean gameContextBean = getGame().getGameContextBean();
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        ShipDiscart shipDiscart = ship.getShipdiscart();
        PlayerHand playerHand = getPlayerHand();
        try {
            x = Integer.parseInt(inputCommand.getAttributesMap().get("x"));
            y = Integer.parseInt(inputCommand.getAttributesMap().get("y"));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            shipDiscart.addComponent(shipComponent);
            messageBean.setPlayer(getPlayer());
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
    private void StopRemovingComponentsCommand(InputCommand inputCommand) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputCommand.getMessageId());
        messageBean.setPrompt("You stopped removing components");
        send(messageBean);
        playerFiniteStateMachine.transition(new ShipCheckState(game, playerFiniteStateMachine));
    }
}
