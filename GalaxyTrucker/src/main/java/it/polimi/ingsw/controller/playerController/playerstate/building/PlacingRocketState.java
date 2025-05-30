package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.utils.EventType;
import it.polimi.ingsw.utils.LogUtils;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;
/**
 * Represents the state of a player in the Galaxy Trucker game when they have
 * finished building their ship (or the timer has forced them to stop) and are
 * now required to place their rocket on the flight board to determine their
 * starting position for the flight phase.
 */
public class PlacingRocketState extends PlayerState {
    public PlacingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands() {

        super.initializeCommands();
        initializeCommand(new CommandDefinition(CommandName.PR,
                "<index>(1-4)",
                "place your rocket"), this::PlaceRocketCommand);
    }



    @Override
    protected void automaticAction() {
        longWait();

        int max = game.getActivePlayerListSize();
        int i=1;

        //Places the rocket in the first free position in the flight route
        while(i<=max) {
            try{

                //Try to set the starting position of the player as i
                game.getFlightBoard().setStartingPos(getPlayer(), i);
                break;
            } catch (InvalidIndexException e) {
                throw new RuntimeException(e);
            } catch (AlreadyTakenPositionException e) {
                //If that position is already taken, try the next one
                i++;
            }
        }

        messageBean.setFlightBoard(game.getFlightBoard());
        registerEvent(LogUtils.get(EventType.PLACE_ROCKET, i), messageBean);
        playerFiniteStateMachine.transition(PlayerStateName.CHECK_SHIP);
    }
}
