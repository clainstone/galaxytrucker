package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.exceptions.OutOfBoundException;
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
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

/**
 * Represents the state of a player who is in the process of fixing their ship during gameplay.
 * This state allows players to perform specific actions, such as checking their ship and removing components from it.
 */
public class BuildingShipFixState extends PlayerState {

    private ShipCheckState shipCheckState;

    public BuildingShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.CS,
                "",
                "check your ship"), this::CheckShipCommand);

        initializeCommand(new CommandDefinition(CommandName.RM,
                "<x>(1-7), <y>(1-5)",
                "remove a component"), this::RemoveComponentCommand);
    }

    /**
     * Executes the process of removing a component from the player's ship at specified coordinates
     * and adding it to the ship's discard pile. The method handles various conditions, such as
     * invalid input, empty coordinates, and soldered components
     * @param inputCommand an InputCommand object containing the attributes of the command.
     */
    private void RemoveComponentCommand(InputCommand inputCommand) {
        int x;
        int y;
        Ship ship = getPlayer().getShip();
        ShipComponent shipComponent;
        ShipDiscart shipDiscart = ship.getShipdiscart();
        try {

            //0
            x = Integer.parseInt(inputCommand.getAttributesList().get(0));

            //1
            y = Integer.parseInt(inputCommand.getAttributesList().get(1));
            Coordinates coordinates = new Coordinates(x, y);
            shipComponent = ship.removeComponentAt(coordinates);
            shipDiscart.addComponent(shipComponent);
            messageBean.setPlayer(getPlayer());
            messageBean.setPrompt("You removed the component, now has been placed in your ship discard");
            messageBean.setStatusCode(StatusCode.OK);
            send(messageBean);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            messageBean.setPrompt("Invalid input");
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        } catch (EmptyCoordinatesException | SolderedComponentException | InvalidIndexException e) {
            messageBean.setPrompt(e.getMessage());
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            send(messageBean);
        }
    }

    /**
     * Processes an input command by transitioning the player state to CHECK_SHIP
     * and delegating the command handling to that state.
     * @param inputCommand an InputCommand object containing details of the command.
     */
    private void CheckShipCommand(InputCommand inputCommand) {
        playerFiniteStateMachine.transition(PlayerStateName.CHECK_SHIP);
        playerFiniteStateMachine.acceptMessage(inputCommand);
    }




    @Override
    protected void automaticAction() {
        getPlayer().setHasLost(true);
        gameController.handleTurn();
    }
}
