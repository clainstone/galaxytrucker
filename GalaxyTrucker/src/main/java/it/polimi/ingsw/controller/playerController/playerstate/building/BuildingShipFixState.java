package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.client.CommandDefinition;
import it.polimi.ingsw.client.CommandName;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;

import java.util.ArrayList;

/**
 * Represents the state of a player in the process of fixing their ship during gameplay.
 * This state allows players to perform specific actions: checking their ship and removing components from it.
 */
public class BuildingShipFixState extends PlayerState {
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
    public BuildingShipFixState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
        if (!playerFiniteStateMachine.getPlayer().getPlayerIsOnline()) automaticAction();
    }

    //--------DEBUG SECTION---------
    private void goToEmptyHandState(InputCommand inputCommand) {
        playerFiniteStateMachine.transition(PlayerStateName.EMPTY_HAND);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * initilizes command already available in every other states plus the check ship command {@link CommandName#CHECK} and the remove tile command {@link CommandName#RM}
     * with {@link #initializeCommands()}
     */
    @Override
    protected void initializeCommands() {
        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.CHECK, "", "check ship"), this::CheckShipCommand);

        initializeCommand(new CommandDefinition(CommandName.RM, "<x> <y>", "remove tile"), this::DeleteComponentCommand);
        if (!game.getIsTrial()) {
            initializeCommand(new CommandDefinition(CommandName.TIMER, "", "start the timer"), this::StartNewTimerCommandAfterRocketPlacing);
        }

        //-------DEBUG SECTION--------
        if (game.getFlightBoard().getComponentPool().isCustomModeEnabled()) {
            initializeCommand(new CommandDefinition(CommandName.GTE, "", "go to empty hand state"), this::goToEmptyHandState);
        }
    }

    /**
     * If the player disconnects in this phase loses all his ship component, so he gets defeated.
     * it happens after a long delay, and all of his components are sent to the shipdiscart
     * {@link Ship#removeAndGetAllComponents()},
     * {@link it.polimi.ingsw.model.Ship.ShipDiscard#addComponent(ShipComponent)}
     * <p>
     * then the message is sent via {@link #sendMessage(String, boolean)}
     */
    @Override
    protected void automaticAction() {
        longWait();


        //Retrieves every component from the ship grid
        ArrayList<ShipComponent> allComponents = getPlayer().getShip().removeAndGetAllComponents();

        //Adds every component that was present in the ship grid to the discard area
        for (ShipComponent component : allComponents) {
            getPlayer().getShip().getShipDiscart().addComponent(component);
        }

        getPlayer().setHasLost(true);
        messageBean.setPlayer(getPlayer());

        registerEvent(LogUtils.get(EventType.DISCONNECTED_BUILDING), messageBean);
        sendMessage(null, true);

        handleTurn();
    }
}
