package it.polimi.ingsw.controller.playerController.playerstate.building;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.exceptions.AlreadyTakenPositionException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Board.FlightBoard;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;

public class PlacingRocketState extends PlayerState {
    public PlacingRocketState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        setName("PLACING_ROCKET_STATE", messageBean);
        GameContextBean gameContextBean = game.getGameContextBean();
        grantCommand("PLACE_ROCKET", this::PlaceRocketCommand);
        messageBean.addCommand("PLACE_ROCKET");
        messageBean.setPrompt("Place your rocket on the flight board");
        send(messageBean);
    }

    private void PlaceRocketCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputMessage.getMessageId());
        FlightBoard flightBoard = game.getFlightBoard();
        try {
            int position = Integer.parseInt(inputMessage.getAttributesMap().get("index"));
            synchronized (flightBoard) {
                flightBoard.setStartingPos(getPlayer(), position);
                messageBean.setFlightBoard(flightBoard);
                messageBean.setPrompt("You have correctly set your position on the flight board");
                send(messageBean);
            }
        } catch (NumberFormatException e) {
            messageBean.setPrompt("Invalid input");
            send(messageBean);
            return;
        } catch (InvalidIndexException | AlreadyTakenPositionException e) {
            messageBean.setPrompt(e.getMessage());
            send(messageBean);
            return;
        }
        playerFiniteStateMachine.transition(new ShipCheckState(game, playerFiniteStateMachine));
    }
}
