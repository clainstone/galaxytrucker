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
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.tui.CommandName;

public class PlacingRocketState extends PlayerState {
    public PlacingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        super(game, playerFiniteStateMachine, playerStateName);
    }

    @Override
    protected void initializeCommands(MessageBean messageBean) {
        initializeCommand(new CommandDefinition(CommandName.PR,
                "<index>(1-4)",
                "place your rocket"), this::PlaceRocketCommand);
    }

    /**
     * Executes the action of placing a rocket at a specified position on the flight board.
     * @param inputCommand the input command containing attributes for executing the placement action.
     *
     */
    private void PlaceRocketCommand(InputCommand inputCommand) {
        try {

            //0
            int position = Integer.parseInt(inputCommand.getAttributesList().get(0));

            game.getFlightBoard().setStartingPos(getPlayer(), position);
            messageBean.setFlightBoard(game.getFlightBoard());
            messageBean.setStatusCode(StatusCode.OK);
            send(messageBean);
            playerFiniteStateMachine.transition(PlayerStateName.CHECK_SHIP);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt("Invalid input");
            send(messageBean);
        } catch (InvalidIndexException | AlreadyTakenPositionException e) {
            messageBean.setStatusCode(StatusCode.BAD_REQUEST);
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
        }
    }



    @Override
    protected void automaticAction() {

    }
}
